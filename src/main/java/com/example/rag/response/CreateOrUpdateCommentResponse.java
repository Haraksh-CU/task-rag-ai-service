package com.example.rag.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrUpdateCommentResponse {
    private Long id;
    private Long taskId;
    private Long subtaskId;
    private String comment;
    private String userType;
    private String userCode;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
