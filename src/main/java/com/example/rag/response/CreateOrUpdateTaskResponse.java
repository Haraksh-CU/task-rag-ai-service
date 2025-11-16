package com.example.rag.response;

import com.example.rag.enums.TaskCategoryEnum;
import com.example.rag.enums.TaskPriorityEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrUpdateTaskResponse {
    private Long id;
    private String title;
    private String description;
    private TaskPriorityEnum priority;
    private TaskCategoryEnum status;
    private LocalDateTime deadlineDate;
}
