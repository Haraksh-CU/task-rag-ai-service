package com.example.rag.controller;

import com.example.rag.model.Comment;
import com.example.rag.request.CreateCommentRequest;
import com.example.rag.request.CreateOrUpdateSubtaskRequest;
import com.example.rag.request.CreateOrUpdateTaskRequest;
import com.example.rag.request.UpdateCommentRequest;
import com.example.rag.response.CreateOrUpdateCommentResponse;
import com.example.rag.response.CreateOrUpdateSubTaskResponse;
import com.example.rag.response.CreateOrUpdateTaskResponse;
import com.example.rag.response.TaskResponse;
import com.example.rag.service.CommentService;
import com.example.rag.service.SubtaskService;
import com.example.rag.service.TaskHelperService;
import com.example.rag.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;
    private final TaskHelperService taskHelperService;
    private final SubtaskService subtaskService;
    private final CommentService commentService;

    /**
     * Create a task with title + description (no attachments)
     */
    @PostMapping("/")
    public ResponseEntity<CreateOrUpdateTaskResponse> createTask(@RequestBody CreateOrUpdateTaskRequest request) {
        CreateOrUpdateTaskResponse response = taskHelperService.createNewTask(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/")
    public ResponseEntity<List<TaskResponse>> getAllTasks(@RequestParam(value = "page",defaultValue = "0") int page,
                                                          @RequestParam(value = "size",defaultValue = "20") int size) {
        List<TaskResponse> responses = taskService.getAllTasks(page, size);
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<CreateOrUpdateTaskResponse> updateTask(@PathVariable Long taskId, @RequestBody CreateOrUpdateTaskRequest request) {
        CreateOrUpdateTaskResponse response = taskHelperService.updateExistingTask(taskId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long taskId) {
        taskService.deleteTask(taskId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Upload multiple attachments for an existing task
     */
    @PostMapping("/{taskId}/attachments")
    public ResponseEntity<List<TaskResponse.AttachmentResponse>> uploadAttachments(
            @PathVariable Long taskId,
            @RequestParam("files") List<MultipartFile> files) throws IOException {

        List<TaskResponse.AttachmentResponse> responses = taskHelperService.getAttachmentResponses(taskId, files);

        return ResponseEntity.ok(responses);
    }

    /**
     * Combined endpoint — Create task + upload attachments
     */
    @PostMapping("/with-attachments")
    public ResponseEntity<TaskResponse> createTaskWithAttachments(@ModelAttribute CreateOrUpdateTaskRequest request)
            throws IOException {

        TaskResponse response = taskHelperService.getTaskResponse(request);

        return ResponseEntity.ok(response);
    }

    /**
     * Get all text chunks for a task
     */
    @GetMapping("/{taskId}/chunks")
    public ResponseEntity<List<String>> getTaskChunks(@PathVariable Long taskId) {
        return ResponseEntity.ok(taskService.getTaskChunks(taskId));
    }

    /**
     * add subtask to existing task
     */
    @PostMapping("/{taskId}/subtasks")
    public ResponseEntity<CreateOrUpdateSubTaskResponse> addSubtask(@PathVariable Long taskId, @RequestBody CreateOrUpdateSubtaskRequest request) {
        CreateOrUpdateSubTaskResponse response = taskHelperService.addSubtask(taskId, request);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/{taskId}/subtasks")
    public ResponseEntity<List<CreateOrUpdateSubTaskResponse>> getSubtaskByTaskId(@PathVariable Long taskId) {
        List<CreateOrUpdateSubTaskResponse> responses = subtaskService.getSubtasksByTaskId(taskId);
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/subtasks/{subtaskId}")
    public ResponseEntity<CreateOrUpdateSubTaskResponse> updateSubtask(@PathVariable Long subtaskId, @RequestBody CreateOrUpdateSubtaskRequest request) {
        CreateOrUpdateSubTaskResponse response = taskHelperService.updateSubtask(subtaskId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/subtasks/{subtaskId}")
    public ResponseEntity<Void> deleteSubtask(@PathVariable Long subtaskId) {
        subtaskService.deleteSubTask(subtaskId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{taskId}/attachments")
    public ResponseEntity<List<TaskResponse.AttachmentResponse>> getAttachmentsByTaskId(@PathVariable Long taskId) {
        List<TaskResponse.AttachmentResponse> responses = taskService.getAttachmentsByTaskId(taskId);
        return ResponseEntity.ok(responses);
    }

    @DeleteMapping("/attachments/{attachmentId}")
    public ResponseEntity<Void> deleteAttachment(@PathVariable Long attachmentId) {
        taskService.deleteAttachment(attachmentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{taskId}/comments")
    public ResponseEntity<List<CreateOrUpdateCommentResponse>> getCommentsByTaskId(@PathVariable Long taskId) {
        List<CreateOrUpdateCommentResponse> responses = commentService.getCommentsByTaskId(taskId);
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/{taskId}/comment")
    public ResponseEntity<CreateOrUpdateCommentResponse> addComment(@PathVariable Long taskId, @RequestBody CreateCommentRequest request) {
        CreateOrUpdateCommentResponse response = commentService.addComment(taskId, request);
        return ResponseEntity.ok(response);
    }
    @PutMapping("/comment/{commentId}")
    public ResponseEntity<CreateOrUpdateCommentResponse> updateComment(@PathVariable Long commentId, @RequestBody UpdateCommentRequest updatedComment) {
        CreateOrUpdateCommentResponse response = commentService.updateComment(commentId, updatedComment.getComment());
        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/comment/{commentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long commentId) {
        commentService.deleteComment(commentId);
        return ResponseEntity.noContent().build();
    }

}
