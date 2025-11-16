package com.example.rag.repository;

import com.example.rag.model.DocumentChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, Long> {

    @Query(value = """
            SELECT d.content 
            FROM documents d
            CROSS JOIN (SELECT CAST(?1 AS vector) AS query_vec) AS q
            ORDER BY d.embedding <-> q.query_vec
            LIMIT ?2
            """, nativeQuery = true)
    List<String> findTopKNearestNeighbors(String embedding, int k);

    List<DocumentChunk> findByDocumentNameOrderByChunkIndex(String documentName);
}