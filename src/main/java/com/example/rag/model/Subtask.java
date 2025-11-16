package com.example.rag.model;

import com.example.rag.enums.TaskPriorityEnum;
import com.example.rag.enums.TaskStatusEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;


@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sub_task")
public class Subtask extends AbstractEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;
    private String title;
    @Column(columnDefinition = "text")
    private String description;
    @Enumerated(EnumType.STRING)
    private TaskPriorityEnum priority;
    private String assignedTo;
    @Enumerated(EnumType.STRING)
    private TaskStatusEnum status;
    private String createdBy;
    private LocalDateTime deadlineDate;
}
