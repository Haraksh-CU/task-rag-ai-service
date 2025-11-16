package com.example.rag.service;

import com.example.rag.enums.TaskChunkSourceEnum;
import com.example.rag.enums.TaskPriorityEnum;
import com.example.rag.enums.TaskCategoryEnum;
import com.example.rag.mapper.TaskMapper;
import com.example.rag.model.*;
import com.example.rag.repository.*;
import com.example.rag.request.CreateOrUpdateTaskRequest;
import com.example.rag.response.TaskResponse;
import com.example.rag.utils.LocalDateTimeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskChunkRepository taskChunkRepository;
    private final TaskAttachmentRepository taskAttachmentRepository;
    private final AttachmentChunkRepository attachmentChunkRepository;
    private final EmbeddingService embeddingService;
    private final ChunkingService chunkingService;
    private static final int CHUNK_MAX_WORDS = 220;
    private static final int CHUNK_OVERLAP = 40;
    private final TextExtractorService textExtractorService;
    private final FileService fileService;
    private final VectorStoreService vectorStoreService;

    @Transactional
    public Task createTask(User user, String title, String description, TaskPriorityEnum priority, TaskCategoryEnum status, Long deadlineDate) {
        Task t = Task.builder()
                .title(title)
                .description(description)
                .status(status)
                .priority(priority)
                .createdBy(user)
                .deadlineDate(LocalDateTimeUtil.epocToLocalDateTime(deadlineDate))
                .build();
        Task saved = taskRepository.save(t);

        // chunk title and description
        List<String> toChunk = new ArrayList<>();
        if (Objects.nonNull(title) && !title.isBlank()) toChunk.add("Task Title: " + title);
        if (Objects.nonNull(description) && !description.isBlank()) toChunk.add("Task Description: "+description);
        // produce chunks list
        return chunkAndEmbedTaskChunk(saved, toChunk, TaskChunkSourceEnum.TASK, saved.getId());
    }

    @Transactional
    public Task updateTask(Long taskId, CreateOrUpdateTaskRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        task.setTitle(Objects.nonNull(request.getTitle()) ? request.getTitle() : task.getTitle());
        task.setDescription(Objects.nonNull(request.getDescription()) ? request.getDescription() : task.getDescription());
        task.setPriority(Objects.nonNull(request.getPriority()) ? request.getPriority() : task.getPriority());
        task.setStatus(Objects.nonNull(request.getStatus()) ? request.getStatus() : task.getStatus());
        task.setDeadlineDate(Objects.nonNull(request.getDeadlineDate()) ? LocalDateTimeUtil.epocToLocalDateTime(request.getDeadlineDate()) : task.getDeadlineDate());
        task=taskRepository.save(task);
        taskChunkRepository.deleteBySourceTypeAndSourceId(TaskChunkSourceEnum.TASK, taskId);
        // re-chunk and re-embed
        List<String> toChunk = new ArrayList<>();
        if (Objects.nonNull(request.getTitle()) && !request.getTitle().isBlank()) toChunk.add("Task Title: " + request.getTitle());
        if (Objects.nonNull(request.getDescription()) && !request.getDescription().isBlank()) toChunk.add("Task Description: "+request.getDescription());
        return chunkAndEmbedTaskChunk(task, toChunk, TaskChunkSourceEnum.TASK, task.getId());
    }

    @Transactional
    public void deleteTask(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        // Delete all chunks automatically via cascade
        List<TaskAttachment> taskAttachment = taskAttachmentRepository.findByTask(task);
        for (TaskAttachment attachment : taskAttachment) {
            boolean isDeleted = fileService.deleteFile(attachment.getFilePath());
            log.info("deleteTask Attachment File: {} {}",attachment.getFileName(), isDeleted);
            attachmentChunkRepository.deleteByAttachment(attachment);
        }
        taskAttachmentRepository.deleteByTask(task);
        taskRepository.delete(task);
    }

    public Task chunkAndEmbedTaskChunk(Task task, List<String> toChunk,TaskChunkSourceEnum sourceEnum,Long sourceId) {
        List<String> chunks = new ArrayList<>();
        for (String part : toChunk) {
            chunks.addAll(chunkingService.chunkText(part, CHUNK_MAX_WORDS, CHUNK_OVERLAP));
        }
        List<float[]> embeddings = embeddingService.embedBatch(chunks);
        for (int i = 0; i < chunks.size(); i++) {
            TaskChunk tc = TaskChunk.builder()
                    .task(task)
                    .chunkIndex(i)
                    .sourceType(sourceEnum)
                    .sourceId(sourceId)
                    .content(chunks.get(i))
                    .embedding(embeddings.size() > i ? embeddings.get(i) : null)
                    .build();
            taskChunkRepository.save(tc);
        }
        return task;
    }

    @Transactional
    public List<TaskAttachment> saveAttachments(List<MultipartFile> files, Long taskId) throws IOException {
        List<TaskAttachment> savedAttachments = new ArrayList<>();
        for (MultipartFile file : files) {
            savedAttachments.add(saveAttachment(file, taskId));
        }
        return savedAttachments;
    }


    @Transactional
    public TaskAttachment saveAttachment(MultipartFile file, Long taskId) throws IOException {
        Optional<Task> task = taskRepository.findById(taskId);
        if (task.isEmpty()) {
            log.warn("Task with id {} not found", taskId);
            return null;
        }
        if (file == null || file.getOriginalFilename() == null) {
            log.warn("Received null file or filename");
            return null;
        }
        String path = fileService.uploadFile(file);
        TaskAttachment att = TaskAttachment.builder()
                .task(task.get())
                .fileName(file.getOriginalFilename())
                .fileType(file.getContentType())
                .filePath(path)
                .processed(false)
                .build();
        TaskAttachment saved = taskAttachmentRepository.save(att);

        // chunk extracted text
        String text = textExtractorService.extract(file);
        List<String> chunks = chunkingService.chunkText(text, CHUNK_MAX_WORDS, CHUNK_OVERLAP);
        List<float[]> embeddings = embeddingService.embedBatch(chunks);

        for (int i = 0; i < chunks.size(); i++) {
            AttachmentChunk ac = AttachmentChunk.builder()
                    .taskId(taskId)
                    .attachment(saved)
                    .chunkIndex(i)
                    .content(chunks.get(i))
                    .embedding(embeddings.size() > i ? embeddings.get(i) : null)
                    .build();
            attachmentChunkRepository.save(ac);
        }
        saved.setProcessed(true);
        return taskAttachmentRepository.save(saved);
    }

    public List<String> getTaskChunks(long taskId) {
        return taskChunkRepository.findByTask_IdOrderByChunkIndex(taskId).stream()
                .map(TaskChunk::getContent).collect(Collectors.toList());
    }

    @Transactional
    public void deleteAttachment(Long id) {
        TaskAttachment attachment = taskAttachmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attachment not found"));
        boolean isDeleted = fileService.deleteFile(attachment.getFilePath());
        log.info("deleteAttachment: "+isDeleted);
        attachmentChunkRepository.deleteByAttachment(attachment);
        taskAttachmentRepository.delete(attachment);
    }

    public List<TaskResponse.AttachmentResponse> getAttachmentsByTaskId(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        List<TaskAttachment> attachmentList = taskAttachmentRepository.findByTask(task);
        return attachmentList.stream()
                .map(TaskMapper::toAttachmentResponse)
                .collect(Collectors.toList());
    }

    public List<TaskResponse> getAllTasks(int page, int size) {
        List<Task> tasks = taskRepository.findAll(PageRequest.of(page, size)).getContent();
        return tasks.stream()
                .map(TaskMapper::toTaskResponse)
                .collect(Collectors.toList());
    }


}
