package com.example.rag.service;

import com.example.rag.enums.TaskChunkSourceEnum;
import com.example.rag.model.Subtask;
import com.example.rag.model.Task;
import com.example.rag.repository.SubtaskRepository;
import com.example.rag.repository.TaskChunkRepository;
import com.example.rag.repository.TaskRepository;
import com.example.rag.request.CreateOrUpdateSubtaskRequest;
import com.example.rag.response.CreateOrUpdateSubTaskResponse;
import com.example.rag.utils.LocalDateTimeUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@AllArgsConstructor
public class SubtaskService {
    private final SubtaskRepository subtaskRepository;
    private final TaskService taskService;
    private final TaskChunkRepository taskChunkRepository;
    private final TaskRepository taskRepository;

    @Transactional
    public Subtask createSubtask(Task task, CreateOrUpdateSubtaskRequest request) {
        Subtask subtask = Subtask.builder()
                .task(task)
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .status(request.getStatus())
                .assignedTo(request.getAssignedTo())
                .createdBy(request.getCreatedBy())
                .deadlineDate(Objects.nonNull(request.getDeadlineDate()) ? LocalDateTimeUtil.epocToLocalDateTime(request.getDeadlineDate()) : null)
                .build();
        subtask = subtaskRepository.save(subtask);
        List<String> toChunk = new ArrayList<>();
        if (Objects.nonNull(subtask.getTitle()) && !subtask.getTitle().isBlank()) toChunk.add("SubTask Title: " + subtask.getTitle());
        if (Objects.nonNull(subtask.getDescription()) && !subtask.getDescription().isBlank()) toChunk.add("SubTask Description: "+subtask.getDescription());
        taskService.chunkAndEmbedTaskChunk(task, toChunk, TaskChunkSourceEnum.SUBTASK, subtask.getId());
        return subtask;
    }
    @Transactional
    public Subtask updateSubtask(Subtask subtask, CreateOrUpdateSubtaskRequest request) {
        subtask.setTitle(Objects.nonNull(request.getTitle()) ? request.getTitle() : subtask.getTitle());
        subtask.setDescription(Objects.nonNull(request.getDescription()) ? request.getDescription() : subtask.getDescription());
        subtask.setPriority(Objects.nonNull(request.getPriority()) ? request.getPriority() : subtask.getPriority());
        subtask.setStatus(Objects.nonNull(request.getStatus()) ? request.getStatus() : subtask.getStatus());
        subtask.setAssignedTo(Objects.nonNull(request.getAssignedTo()) ? request.getAssignedTo() : subtask.getAssignedTo());
        subtask.setCreatedBy(Objects.nonNull(request.getCreatedBy()) ? request.getCreatedBy() : subtask.getCreatedBy());
        subtask.setDeadlineDate(Objects.nonNull(request.getDeadlineDate()) ?  LocalDateTimeUtil.epocToLocalDateTime(request.getDeadlineDate()) : subtask.getDeadlineDate());
        subtask = subtaskRepository.save(subtask);
        taskChunkRepository.deleteBySourceTypeAndSourceId(TaskChunkSourceEnum.SUBTASK, subtask.getId());
        List<String> toChunk = new ArrayList<>();
        if (Objects.nonNull(subtask.getTitle()) && !subtask.getTitle().isBlank()) toChunk.add("SubTask Title: " + subtask.getTitle());
        if (Objects.nonNull(subtask.getDescription()) && !subtask.getDescription().isBlank()) toChunk.add("SubTask Description: "+subtask.getDescription());
        taskService.chunkAndEmbedTaskChunk(subtask.getTask(), toChunk, TaskChunkSourceEnum.SUBTASK,subtask.getId());
        return subtask;
    }

    @Transactional
    public void deleteSubTask(Long id) {
        Subtask subTask = subtaskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        // Delete all chunks automatically via cascade
        taskChunkRepository.deleteBySourceTypeAndSourceId(TaskChunkSourceEnum.SUBTASK, subTask.getId());
        subtaskRepository.delete(subTask);
    }

    public List<CreateOrUpdateSubTaskResponse> getSubtasksByTaskId(Long taskId) {
        Optional<Task> task = taskRepository.findById(taskId);
        if (task.isEmpty()) {
            throw new RuntimeException("Task not found");
        }
        List<CreateOrUpdateSubTaskResponse> responses = new ArrayList<>();
        for (Subtask subtask : task.get().getSubtasks()) {
            CreateOrUpdateSubTaskResponse response = CreateOrUpdateSubTaskResponse.builder()
                    .id(subtask.getId())
                    .title(subtask.getTitle())
                    .description(subtask.getDescription())
                    .assignedTo(subtask.getAssignedTo())
                    .status(subtask.getStatus())
                    .priority(subtask.getPriority())
                    .deadlineDate(subtask.getDeadlineDate())
                    .build();
            responses.add(response);
        }
        return responses;
    }
}
