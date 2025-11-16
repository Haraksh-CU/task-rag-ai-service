package com.example.rag.model;

import com.example.rag.type.VectorType;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
@Table(name = "documents")
public class DocumentChunk {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "document_name")
    private String documentName;

    @Column(name = "chunk_index")
    private Integer chunkIndex;

    @Column(columnDefinition = "text")
    private String content;

   @Column(columnDefinition = "vector(384)")
    @Type(VectorType.class)
    private float[] embedding;
}