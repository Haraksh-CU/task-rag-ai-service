package com.example.rag.service;

import com.example.rag.mapper.TaskMapper;
import com.example.rag.model.Subtask;
import com.example.rag.model.Task;
import com.example.rag.model.TaskAttachment;
import com.example.rag.model.User;
import com.example.rag.repository.SubtaskRepository;
import com.example.rag.repository.TaskRepository;
import com.example.rag.request.CreateOrUpdateSubtaskRequest;
import com.example.rag.request.CreateOrUpdateTaskRequest;
import com.example.rag.response.CreateOrUpdateSubTaskResponse;
import com.example.rag.response.CreateOrUpdateTaskResponse;
import com.example.rag.response.TaskResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class TaskHelperService {
    private final TaskService taskService;
    private final SubtaskService subtaskService;
    private final TaskRepository taskRepository;
    private final SubtaskRepository subtaskRepository;

    public CreateOrUpdateTaskResponse createNewTask(CreateOrUpdateTaskRequest request) {
        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setEmail("test@gmail.com");
        currentUser.setUsername("Test User");

        Task task = taskService.createTask(
                currentUser,
                request.getTitle(),
                request.getDescription(),
                request.getPriority(),
                request.getStatus(),
                request.getDeadlineDate()
        );

        return TaskMapper.toCreateOrUpdateTaskResponse(task);
    }


    public CreateOrUpdateTaskResponse updateExistingTask(Long taskId, CreateOrUpdateTaskRequest request) {
        Task task = taskService.updateTask(taskId, request);
        return TaskMapper.toCreateOrUpdateTaskResponse(task);
    }

    public List<TaskResponse.AttachmentResponse> getAttachmentResponses(Long taskId, List<MultipartFile> files) throws IOException {
        List<TaskAttachment> attachments = taskService.saveAttachments(files, taskId);

        return attachments.stream()
                .map(att -> TaskResponse.AttachmentResponse.builder()
                        .id(att.getId())
                        .fileName(att.getFileName())
                        .fileType(att.getFileType())
                        .filePath(att.getFilePath())
                        .processed(att.getProcessed())
                        .build())
                .collect(Collectors.toList());
    }

    //needs updation
    public TaskResponse getTaskResponse(CreateOrUpdateTaskRequest request) throws IOException {
        // Mock user (replace with logged-in user)
        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setUsername("Test User");

        Task task = taskService.createTask(
                currentUser,
                request.getTitle(),
                request.getDescription(),
                request.getPriority(),
                request.getStatus(),
                request.getDeadlineDate()
        );

        List<TaskAttachment> attachments = List.of();
        if (request.getAttachments() != null && !request.getAttachments().isEmpty()) {
            attachments = taskService.saveAttachments(request.getAttachments(), task.getId());
        }

        return TaskMapper.toTaskResponse(task);
    }

    public CreateOrUpdateSubTaskResponse addSubtask(Long taskId, CreateOrUpdateSubtaskRequest request) {
        Optional<Task> task = taskRepository.findById(taskId);
        if (task.isEmpty()) {
            throw new RuntimeException("Task with id " + taskId + " not found");
        }
        return TaskMapper.toCreateOrUpdateSubTaskResponse(subtaskService.createSubtask(task.get(), request));
    }


    public CreateOrUpdateSubTaskResponse updateSubtask(Long taskId, CreateOrUpdateSubtaskRequest request) {
        Optional<Subtask> subtask = subtaskRepository.findById(taskId);
        if (subtask.isEmpty()) {
            throw new RuntimeException("subTask with id " + taskId + " not found");
        }
       return TaskMapper.toCreateOrUpdateSubTaskResponse(subtaskService.updateSubtask(subtask.get(), request));
    }
}
