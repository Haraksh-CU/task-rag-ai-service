package com.example.rag.response;

import com.example.rag.enums.TaskPriorityEnum;
import com.example.rag.enums.TaskCategoryEnum;
import com.example.rag.enums.TaskStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private TaskPriorityEnum priority;
    private TaskCategoryEnum status;
    private String createdBy;
    private LocalDateTime deadlineDate;
    private List<SubTaskResponse> subtasks;
    private List<CommentResponse> comments;
    private List<AttachmentResponse> attachments;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AttachmentResponse {
        private Long id;
        private String fileName;
        private String fileType;
        private String filePath;
        private boolean processed;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SubTaskResponse {
        private Long id;
        private String title;
        private String description;
        private TaskPriorityEnum priority;
        private TaskStatusEnum status;
        private String assignedTo;
        private String createdBy;
        private LocalDateTime deadlineDate;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CommentResponse {
        private Long id;
        private String comment;
        private String userCode;
        private LocalDateTime commentedAt;
    }

}
