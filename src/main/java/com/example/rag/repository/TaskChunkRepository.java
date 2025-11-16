package com.example.rag.repository;

import com.example.rag.enums.TaskChunkSourceEnum;
import com.example.rag.model.TaskChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskChunkRepository extends JpaRepository<TaskChunk, Long> {

    @Query(value = """
        SELECT c.content
        FROM task_chunks c
        CROSS JOIN (SELECT CAST(?1 AS vector) AS query_vec) AS q
        ORDER BY c.embedding <-> q.query_vec
        LIMIT ?2
        """, nativeQuery = true)
    List<String> findTopKContentsByEmbedding(String embeddingLiteral, int k);

    @Query(value = """
        SELECT * FROM task_chunks 
        ORDER BY embedding <-> CAST(:embedding AS vector)
        LIMIT :limit
        """, nativeQuery = true)
    List<TaskChunk> findSimilar(@Param("embedding") float[] embedding, @Param("limit") int limit);

    List<TaskChunk> findByTask_IdOrderByChunkIndex(Long taskId);

    int deleteByTask_Id(Long taskId);

    void deleteBySourceTypeAndSourceId(TaskChunkSourceEnum sourceType, Long sourceId);
}
