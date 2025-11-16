package com.example.rag.service;

import com.example.rag.enums.TaskChunkSourceEnum;
import com.example.rag.mapper.TaskMapper;
import com.example.rag.model.Comment;
import com.example.rag.model.Task;
import com.example.rag.repository.CommentRepository;
import com.example.rag.repository.TaskChunkRepository;
import com.example.rag.repository.TaskRepository;
import com.example.rag.request.CreateCommentRequest;
import com.example.rag.response.CreateOrUpdateCommentResponse;
import com.example.rag.utils.LocalDateTimeUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;
    private final TaskService taskService;
    private final TaskRepository taskRepository;
    private final TaskChunkRepository taskChunkRepository;

    @Transactional
    public CreateOrUpdateCommentResponse addComment(Long taskId, CreateCommentRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        Comment comment = Comment.builder()
                .task(task)
                .subtaskId(request.getSubtaskId())
                .comment(request.getComment())
                .userType(request.getUserType())
                .userCode(request.getUserCode())
                .commentedAt(LocalDateTimeUtil.getCurrentDateTimeInKolkata())
                .build();
        comment = commentRepository.save(comment);
        List<String> toChunk = new ArrayList<>();
        toChunk.add("Comment: " + comment.getComment());
        taskService.chunkAndEmbedTaskChunk(task, toChunk, TaskChunkSourceEnum.COMMENT, comment.getId());
        return TaskMapper.toCreateOrUpdateCommentResponse(comment);
    }

    // add check for user permission
    @Transactional
    public CreateOrUpdateCommentResponse updateComment(Long commentId, String updatedComment) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        comment.setComment(updatedComment);
        commentRepository.save(comment);
        Task task = taskRepository.findById(comment.getTask().getId())
                .orElseThrow(() -> new RuntimeException("Task not found"));
        taskChunkRepository.deleteBySourceTypeAndSourceId(TaskChunkSourceEnum.COMMENT, commentId);
        List<String> toChunk = new ArrayList<>();
        toChunk.add("Comment: " + comment.getComment());
        taskService.chunkAndEmbedTaskChunk(task, toChunk, TaskChunkSourceEnum.COMMENT, commentId);
        return TaskMapper.toCreateOrUpdateCommentResponse(comment);
    }

    // add check for user permission
    @Transactional
    public void deleteComment(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        taskChunkRepository.deleteBySourceTypeAndSourceId(TaskChunkSourceEnum.COMMENT, commentId);
        commentRepository.delete(comment);
    }

    public List<CreateOrUpdateCommentResponse> getCommentsByTaskId(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        List<Comment> comments = commentRepository.findByTask(task);
        return comments.stream()
                .map(TaskMapper::toCreateOrUpdateCommentResponse)
                .toList();
    }

}
