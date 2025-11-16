package com.example.rag.request;

import com.example.rag.enums.TaskPriorityEnum;
import com.example.rag.enums.TaskStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrUpdateSubtaskRequest {
    private String title;
    private String description;
    private TaskPriorityEnum priority;
    private TaskStatusEnum status;
    private String assignedTo;
    private String createdBy;
    private Long deadlineDate;
}
