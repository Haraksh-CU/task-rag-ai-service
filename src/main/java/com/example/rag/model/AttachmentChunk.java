package com.example.rag.model;

import com.example.rag.type.VectorType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.util.List;

@Entity
@Table(name = "attachment_chunks")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class AttachmentChunk extends AbstractEntity {

    private Long taskId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attachment_id")
    private TaskAttachment attachment;

    @Column(name = "chunk_index", nullable = false)
    private Integer chunkIndex;

    @Column(columnDefinition = "text", nullable = false)
    private String content;

    @Column(columnDefinition = "vector(384)")
    @Type(VectorType.class)
    private float[] embedding;
}
