package com.example.rag.service;

import com.example.rag.client.EmbedClient;
import com.example.rag.client.OllamaClient;
import com.example.rag.enums.TaskStatusEnum;
import com.example.rag.model.*;
import com.example.rag.repository.CommentRepository;
import com.example.rag.repository.SubtaskRepository;
import com.example.rag.repository.TaskRepository;
import com.example.rag.response.AiQueryResponse;
import com.example.rag.utils.LocalDateTimeUtil;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RagService {

    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStore;
    private final OllamaClient ollamaClient;
    private final CommentRepository commentRepository;
    private final SubtaskRepository subtaskRepository;
    private final TaskRepository taskRepository;


    public String answer(String query) {
        float[] qEmb = embeddingService.embed(query);
        List<String> top = vectorStore.findTopKByVector(qEmb, 5);
        if (top.isEmpty()) {
            return "No context found for your question.";
        }
        String context = String.join("\n\n", top);
         String prompt = """
                You are a helpful assistant. Use the following context to answer the question.
                Do not make up any information. If the answer is not contained within the context, respond with "I don't know".
                Context:
                %s
                
                Question:
                %s
                
                Provide a detailed, informative, and clear answer.
                """.formatted(context, query);
        return ollamaClient.generate(prompt);
    }

    public AiQueryResponse processTask(String query, Long currentTaskId) {
        String context = buildRichContext(query, currentTaskId);

        String prompt = """
                You are TaskFlow AI — a structured, intelligent assistant built to analyze tasks and respond in a JSON structure.
                
                Your first responsibility is to determine the **intent** of the user query:
                - If it is a **task-related or analytical query** (e.g. asking for summary, plan, risks, next steps, deadlines, progress, etc.), respond with a detailed structured JSON as shown below.
                - If it is **casual, emotional, greeting, personal, or irrelevant to any task**, do NOT invent task information. Leave all structured fields empty and reply only through the "other" field with a polite, human-like, friendly message.
                - if the query is ambiguous, prioritize safety and avoid fabricating task details.
                - Always fill answer field with a natural conversational response.
                - ALWAYS return only one valid JSON object.Output pure JSON, not a string. Do not wrap it in quotes or escape characters.
                - Do not include "Sure", "Here is", "```json", or any text outside the braces.
                - it's not conversational, respond directly to query using only the context without a follow up question.
                
                === CONTEXT (from system) ===
                %s
                
                === USER QUERY ===
                %s
                
                === CURRENT DATE ===
                %s
                
                You must output ONLY a valid JSON object (no markdown, no extra words, no explanations):
                
                {
                  "summary": "string — short summary of the task or query",
                  "actionPlan": ["string steps — actionable points to complete the task"],
                  "risks": ["string risks — possible problems or blockers"],
                  "deadlineSuggestion": "string — realistic date or timeframe for task completion",
                  "nextSteps": ["string — logical next steps to move forward"],
                  "other": "string — used for greetings, friendly responses, or insights not fitting above",
                  "answer": "string (natural conversational answer)",
                }
                
                Rules:
                - Never make up or guess information that isn’t clearly supported by context.
                - If the query is not about a task, respond with **only "other"** (all other fields empty or blank).
                - Keep tone professional, concise, and polite.
                - Ensure output is **strictly valid JSON** (no markdown or commentary).
                - Do not include reasoning, prefaces, or explanations.
                
                Examples:
                
                User query: "Hi"
                → {
                  "summary": "",
                  "actionPlan": [],
                  "risks": [],
                  "deadlineSuggestion": "",
                  "nextSteps": [],
                  "other": "Hey there! 😊 How can I help you with your tasks today?"
                  "answer": ""
                }
                
                User query: "Summarize integration plan"
                → {
                  "summary": "Integrate Spring Boot 2.1.2 with PostgreSQL 16 version.",
                  "actionPlan": ["Review documentation", "Upgrade PostgreSQL", "Test after upgrade"],
                  "risks": ["Compatibility issues", "Data migration errors"],
                  "deadlineSuggestion": "2025-11-12T14:00",
                  "nextSteps": ["Backup data", "Verify compatibility with PostgreSQL 16"],
                  "other": ""
                  "answer": "You should update the PostgreSQL driver and verify compatibility before integrating Spring Boot 2.1.2 with PostgreSQL 16. Don’t forget to run tests and back up your data."
                }
                
                ALWAYS return only one valid JSON object.\s
                Do not include "Sure", "Here is", "```json", or any text outside the braces.
                """.formatted(context.isBlank() ? "(no prior context)" : context, query, LocalDateTimeUtil.getCurrentDateTimeInKolkata());



        String rawJson = ollamaClient.generate(prompt);
        rawJson = sanitizeJson(rawJson);
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        try {
            // First attempt: direct parse
            return mapper.readValue(rawJson.trim(), AiQueryResponse.class);

        } catch (Exception e) {
            // Try to extract valid JSON substring safely
            int start = rawJson.indexOf("{");
            int end = rawJson.lastIndexOf("}");
            if (start != -1 && end != -1 && end > start) {
                String cleaned = rawJson.substring(start, end + 1);
                try {
                    return mapper.readValue(cleaned, AiQueryResponse.class);
                } catch (Exception ex) {
                    // fallback to generic response
                    return AiQueryResponse.builder()
                            .summary("AI response could not be parsed correctly.")
                            .actionPlan(List.of("Please retry or refine the query."))
                            .risks(List.of())
                            .deadlineSuggestion("Unknown")
                            .nextSteps(List.of())
                            .other(rawJson) // include raw text for debugging / UI fallback
                            .build();
                }
            } else {
                // no recognizable JSON found at all
                return AiQueryResponse.builder()
                        .summary("No valid JSON found in AI response.")
                        .actionPlan(List.of())
                        .risks(List.of())
                        .deadlineSuggestion("Unknown")
                        .nextSteps(List.of())
                        .other(rawJson)
                        .build();
            }
        }

    }


    public static String sanitizeJson(String rawJson) {
        if (rawJson == null) return "{}";

        // 1. Unwrap quoted JSON if needed
        if (rawJson.startsWith("\"") && rawJson.endsWith("\"")) {
            rawJson = rawJson.substring(1, rawJson.length() - 1);
        }

        // 2. Unescape and normalize
        rawJson = rawJson
                .replace("\\n", "")
                .replace("\\", "")
                .replaceAll(",\\s*([}\\]])", "$1") // remove trailing commas
                .replaceAll("}\\s*\\{", "},{");   // fix concatenated JSON objects

        // 3. Add missing comma between fields (like "}" followed by a quote)
        rawJson = rawJson.replaceAll("\"\\s*\"(\\w+)\":", "\", \"$1\":");

        // 4. Ensure it starts and ends with braces
        if (!rawJson.trim().startsWith("{")) rawJson = "{" + rawJson;
        if (!rawJson.trim().endsWith("}")) rawJson = rawJson + "}";

        return rawJson.trim();
    }


    // does not work
    public SseEmitter streamStructuredResponse(Long taskId, String query) {
        SseEmitter emitter = new SseEmitter(0L);

        String context = buildRichContext(query, taskId);
        CompletableFuture.runAsync(() -> {
            try {
                String systemPrompt = """
                        You are a structured AI task assistant.
                        Given the task context and query, respond as JSON chunks with the following sections:
                        
                        {"section":"summary","text":"..."}
                        {"section":"actionPlan","text":"..."}
                        {"section":"risks","text":"..."}
                        {"section":"deadlineSuggestion","text":"..."}
                        {"section":"nextSteps","text":"..."}
                        
                        Only output JSON objects line by line — no plain text or Markdown.
                        Context: %s
                        Query: %s
                        """.formatted(context, query);

                // Subscribe to the Flux stream
                ollamaClient.generateStream(systemPrompt)
                        .doOnNext(chunk -> {
                            try {
                                log.info("Received chunk: " + chunk);
                                if (chunk.trim().startsWith("{") && chunk.trim().endsWith("}")) {
                                    emitter.send(SseEmitter.event()
                                            .name("chunk")
                                            .data(chunk));
                                    emitter.send(SseEmitter.event().reconnectTime(300));
                                }
                            } catch (Exception e) {
                                try {
                                    emitter.send(SseEmitter.event()
                                            .name("error")
                                            .data(e.getMessage()));
                                } catch (IOException ignored) {
                                }
                            }
                        })
                        .doOnError(error -> {
                            try {
                                emitter.send(SseEmitter.event()
                                        .name("error")
                                        .data(error.getMessage()));
                            } catch (IOException ignored) {
                            }
                            emitter.complete();
                        })
                        .doOnComplete(() -> {
                            try {
                                emitter.send(SseEmitter.event()
                                        .name("complete")
                                        .data("done"));
                            } catch (IOException ignored) {
                            }
                            emitter.complete();
                        })
                        .subscribe();

            } catch (Exception e) {
                try {
                    emitter.send(SseEmitter.event()
                            .name("error")
                            .data(e.getMessage()));
                } catch (IOException ignored) {
                }
                emitter.complete();
            }
        });

        return emitter;
    }


    private String buildRichContext(String query, Long currentTaskId) {
        float[] qEmb = embeddingService.embed(query);

        StringBuilder context = new StringBuilder();

        // === 1. CURRENT TASK FULL DETAILS ===
        if (currentTaskId != null) {
            Task task = taskRepository.findById(currentTaskId)
                    .orElse(null);

            if (task != null) {
                // Load lazy relations efficiently
                Hibernate.initialize(task.getSubtasks());
                Hibernate.initialize(task.getComments());

                context.append("### CURRENT TASK\n");
                context.append("Title: ").append(task.getTitle()).append("\n");
                context.append("Status: ").append(task.getStatus()).append("\n");
                context.append("Priority: ").append(task.getPriority()).append("\n");
                context.append("Deadline: ").append(
                        task.getDeadlineDate() != null ? task.getDeadlineDate() : "None"
                ).append("\n");
                context.append("Created by: ").append(
                        task.getCreatedBy() != null ? task.getCreatedBy().getUsername() : "Unknown"
                ).append("\n");

                if (task.getDescription() != null && !task.getDescription().isBlank()) {
                    context.append("Description:\n").append(task.getDescription().trim()).append("\n");
                }

                // Subtasks
                if (task.getSubtasks() != null && !task.getSubtasks().isEmpty()) {
                    context.append("\n### SUBTASKS\n");
                    task.getSubtasks().stream()
                            .sorted(Comparator.comparing(Subtask::getId)) // consistent order
                            .forEach(st -> {
                                String check = "status: "+ st.getStatus().name();
                                context.append(String.format("%s %s\n", check, st.getTitle()));
                                if (st.getAssignedTo() != null) {
                                    context.append("   → Assignee: ").append(st.getAssignedTo()).append("\n");
                                }
                                if (st.getDeadlineDate() != null) {
                                    context.append("   → Due: ").append(st.getDeadlineDate()).append("\n");
                                }
                                if (st.getDescription() != null && !st.getDescription().isBlank()) {
                                    context.append("   → Notes: ").append(st.getDescription().trim()).append("\n");
                                }
                                if (st.getPriority() != null && !st.getPriority().name().isBlank()) {
                                    context.append("   → Priority: ").append(st.getPriority().name()).append("\n");
                                }
                                context.append("\n");
                            });
                } else {
                    context.append("\n### SUBTASKS\n(no subtasks)\n");
                }

                // Comments
                if (task.getComments() != null && !task.getComments().isEmpty()) {
                    context.append("\n### RECENT COMMENTS\n");
                    task.getComments().stream()
                            .sorted(Comparator.comparing(Comment::getCommentedAt).reversed())
                            .limit(10)
                            .forEach(c -> {
                                String user = "User".equals(c.getUserType())
                                        ? (c.getUserCode() != null ? c.getUserCode() : "Unknown")
                                        : c.getUserType();
                                context.append(String.format(
                                        "%s | %s: %s\n",
                                        c.getCommentedAt().toLocalDate(),
                                        user,
                                        c.getComment().trim()
                                ));
                            });
                } else {
                    context.append("\n### RECENT COMMENTS\n(no comments)\n");
                }

                context.append("\n");
            }
        }

        // === 2. RELEVANT TASK CHUNKS (from vector store) ===
//        List<TaskChunk> taskChunks = vectorStore.retrieveRelevantChunks(qEmb, 10);
//        if (!taskChunks.isEmpty()) {
//            context.append("### RELEVANT PAST CONTEXT (Tasks / Subtasks / Comments)\n");
//            taskChunks.forEach(chunk -> {
//                String source = switch (chunk.getSourceType()) {
//                    case TASK -> "TASK: " + chunk.getContent();
//                    case SUBTASK -> {
//                        Subtask st = subtaskRepository.findById(chunk.getSourceId()).orElse(null);
//                        yield "SUBTASK → " + chunk.getTask().getTitle() +
//                                (st != null ? " / " + st.getTitle() : "");
//                    }
//                    case COMMENT -> {
//                        Comment com = commentRepository.findById(chunk.getSourceId()).orElse(null);
//                        String user = com != null ? com.getUserCode() : "?";
//                        yield "COMMENT → " + chunk.getContent() + " (by " + user + ")";
//                    }
//                };
//
//                context.append(String.format("""
//                        ---
//                        [%s]
//                        Source: %s
//                        Content:
//                        %s
//
//                        """, chunk.getSourceType(), source, chunk.getContent().trim()));
//            });
//        }

        // === 3. RELEVANT ATTACHMENTS ===
        List<AttachmentChunk> attachmentChunks = vectorStore.retrieveRelevantAttachmentChunks(qEmb, 3, currentTaskId);
        if (!attachmentChunks.isEmpty()) {
            context.append("### RELEVANT ATTACHMENTS\n");
            attachmentChunks.forEach(chunk -> {
                TaskAttachment att = chunk.getAttachment();
                String fileInfo = att != null
                        ? att.getFileName() + " (ID: " + att.getId() + ")"
                        : "Unknown file";

                context.append(String.format("""
                        ---
                        [FILE] %s
                        Chunk %d:
                        %s
                        
                        """, fileInfo, chunk.getChunkIndex(), chunk.getContent().trim()));
            });
        }

        return context.toString();
    }
}
