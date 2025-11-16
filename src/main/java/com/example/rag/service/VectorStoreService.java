package com.example.rag.service;

import com.example.rag.model.AttachmentChunk;
import com.example.rag.model.DocumentChunk;
import com.example.rag.model.TaskChunk;
import com.example.rag.repository.AttachmentChunkRepository;
import com.example.rag.repository.DocumentChunkRepository;
import com.example.rag.repository.TaskChunkRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class VectorStoreService {

    private final DocumentChunkRepository documentChunkRepository;
    private final TaskChunkRepository taskChunkRepository;
    private final AttachmentChunkRepository attachmentChunkRepository;

    public void saveChunk(String documentName, int chunkIndex, String content, float[] embedding) {
        DocumentChunk chunk = DocumentChunk.builder()
                .chunkIndex(chunkIndex)
                .documentName(documentName)
                .content(content)
                .embedding(embedding)
                .build();
        documentChunkRepository.save(chunk);
    }

    public List<String> findTopKByVector(float[] queryEmbedding, int k) {
        String vectorLiteral = convertToVectorLiteral(queryEmbedding);
        log.info("Query Vector Literal: " + vectorLiteral);
        List<String> context = documentChunkRepository.findTopKNearestNeighbors(vectorLiteral, k);
        log.info("Retrieved " + context.size() + " context chunks from vector store.");
        log.info("Context: " + context);
        return context;
    }

    public List<TaskChunk> retrieveRelevantChunks(float[] query, int limit) {
        return taskChunkRepository.findSimilar(query, limit);
    }

    public List<AttachmentChunk> retrieveRelevantAttachmentChunks(float[] query, int limit, Long taskId) {
        return attachmentChunkRepository.findTopKByQueryEmbedding(query, limit, taskId);
    }

    public String convertToVectorLiteral(float[] v) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < v.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(v[i]);
        }
        sb.append("]");
        return sb.toString();
    }

    private String toPgVectorLiteral(List<Double> v) {
        return "[" + v.stream()
                .map(Object::toString)
                .collect(Collectors.joining(",")) + "]";
    }
}