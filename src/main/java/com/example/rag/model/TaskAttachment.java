package com.example.rag.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "task_attachments")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class TaskAttachment extends AbstractEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id")
    private Task task;
    private String fileName;
    private String fileType;
    private String filePath; // local path or S3 URL
    private Boolean processed;
}