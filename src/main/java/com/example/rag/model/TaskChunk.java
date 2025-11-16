package com.example.rag.model;

import com.example.rag.enums.TaskChunkSourceEnum;
import com.example.rag.type.VectorType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.util.List;

@Entity
@Table(name = "task_chunks")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class TaskChunk extends AbstractEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @Column(name = "chunk_index", nullable = false)
    private Integer chunkIndex;

    @Column(name = "source_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private TaskChunkSourceEnum sourceType;

    private Long sourceId;

    @Column(columnDefinition = "text", nullable = false)
    private String content;

    @Column(columnDefinition = "vector(384)")
    @Type(VectorType.class)
    private float[] embedding;
}
