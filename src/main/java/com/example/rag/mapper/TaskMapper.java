package com.example.rag.mapper;

import com.example.rag.model.Task;
import com.example.rag.model.Subtask;
import com.example.rag.model.Comment;
import com.example.rag.model.TaskAttachment;
import com.example.rag.response.*;
import lombok.AllArgsConstructor;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
@AllArgsConstructor
public final class TaskMapper {

    public static TaskResponse toTaskResponse(Task task) {
        if (task == null) return null;

        List<TaskResponse.SubTaskResponse> subtaskResponses = mapSubtasks(task.getSubtasks());
        List<TaskResponse.CommentResponse> commentResponses = mapComments(task.getComments());

        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .createdBy(task.getCreatedBy() != null ? String.valueOf(task.getCreatedBy().getId()) : null)
                .deadlineDate(task.getDeadlineDate())
                .subtasks(subtaskResponses)
                .comments(commentResponses)
                .attachments(Collections.emptyList())
                .build();
    }

    private static List<TaskResponse.SubTaskResponse> mapSubtasks(List<Subtask> subtasks) {
        if (subtasks == null || subtasks.isEmpty()) return Collections.emptyList();

        return subtasks.stream()
                .filter(Objects::nonNull)
                .map(s -> TaskResponse.SubTaskResponse.builder()
                        .id(s.getId())
                        .title(s.getTitle())
                        .description(s.getDescription())
                        .status(s.getStatus())
                        .priority(s.getPriority())
                        .assignedTo(s.getAssignedTo() != null ? s.getAssignedTo() : null)
                        .createdBy(s.getCreatedBy() != null ? s.getCreatedBy() : null)
                        .deadlineDate(s.getDeadlineDate())
                        .build())
                .collect(Collectors.toList());
    }

    private static List<TaskResponse.CommentResponse> mapComments(List<Comment> comments) {
        if (comments == null || comments.isEmpty()) return Collections.emptyList();

        return comments.stream()
                .filter(Objects::nonNull)
                .map(c -> TaskResponse.CommentResponse.builder()
                        .id(c.getId())
                        .comment(c.getComment())
                        .userCode(c.getUserCode() != null ? c.getUserCode() : null)
                        .commentedAt(c.getCommentedAt())
                        .build())
                .collect(Collectors.toList());
    }

    public static CreateOrUpdateTaskResponse toCreateOrUpdateTaskResponse(Task task) {
        if (task == null) return null;

        return CreateOrUpdateTaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .deadlineDate(task.getDeadlineDate())
                .build();
    }

    public static CreateOrUpdateSubTaskResponse toCreateOrUpdateSubTaskResponse(Subtask subtask) {
        if (subtask == null) return null;

        return CreateOrUpdateSubTaskResponse.builder()
                .id(subtask.getId())
                .title(subtask.getTitle())
                .description(subtask.getDescription())
                .assignedTo(subtask.getAssignedTo())
                .status(subtask.getStatus())
                .priority(subtask.getPriority())
                .deadlineDate(subtask.getDeadlineDate())
                .build();
    }

    public static CreateOrUpdateCommentResponse toCreateOrUpdateCommentResponse(Comment comment) {
        if (comment == null) return null;
        return CreateOrUpdateCommentResponse.builder()
                .id(comment.getId())
                .comment(comment.getComment())
                .userCode(comment.getUserCode())
                .createdAt(comment.getCommentedAt())
                .updatedAt(comment.getUpdatedAt())
                .taskId(comment.getTask().getId())
                .subtaskId(comment.getSubtaskId())
                .userType(comment.getUserType())
                .build();
    }

    public static TaskResponse.AttachmentResponse toAttachmentResponse(TaskAttachment attachment) {
        if (attachment == null) return null;
        return TaskResponse.AttachmentResponse.builder()
                .id(attachment.getId())
                .fileName(attachment.getFileName())
                .fileType(attachment.getFileType())
                .filePath(attachment.getFilePath())
                .processed(attachment.getProcessed())
                .build();
    }
}
