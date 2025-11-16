package com.example.rag.response;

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
public class CreateOrUpdateSubTaskResponse {
    private Long id;
    private String title;
    private String description;
    private String assignedTo;
    private TaskStatusEnum status;
    private TaskPriorityEnum priority;
    private LocalDateTime deadlineDate;
}
