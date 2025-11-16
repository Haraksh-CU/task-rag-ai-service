package com.example.rag.request;

import com.example.rag.enums.TaskPriorityEnum;
import com.example.rag.enums.TaskCategoryEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrUpdateTaskRequest {
    private String title;
    private String description;
    private TaskPriorityEnum priority;
    private TaskCategoryEnum status;
    private Long deadlineDate;
    // Optional attachments (for combined endpoint)
    private List<MultipartFile> attachments;
}
