package com.example.rag.repository;

import com.example.rag.model.AttachmentChunk;
import com.example.rag.model.TaskAttachment;
import com.example.rag.model.TaskChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AttachmentChunkRepository extends JpaRepository<AttachmentChunk, Long> {

    @Query(value = """
        SELECT ac.content
        FROM attachment_chunks ac
        CROSS JOIN (SELECT CAST(?1 AS vector) AS query_vec) AS q
        ORDER BY ac.embedding <-> q.query_vec
        LIMIT ?2
        """, nativeQuery = true)
    List<String> findTopKContentsByEmbedding(String embeddingLiteral, int k);

    @Query(value = """
            SELECT * FROM attachment_chunks
            WHERE task_id = :taskId
            ORDER BY embedding <-> CAST(:embedding AS vector)
            LIMIT :limit
            """, nativeQuery = true)
    List<AttachmentChunk> findTopKByQueryEmbedding(@Param("embedding") float[] embedding, @Param("limit") int limit, @Param("taskId") Long taskId);

    List<AttachmentChunk> findByAttachment_IdOrderByChunkIndex(Long attachmentId);

    void deleteByAttachment(TaskAttachment attachment);
}
