package com.example.rag.repository;

import com.example.rag.model.Task;
import com.example.rag.model.TaskAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskAttachmentRepository extends JpaRepository<TaskAttachment, Long> {
    List<TaskAttachment> findByTask(Task task);
    List<TaskAttachment> findByTaskAndProcessed(Task task, boolean processed);
    List<TaskAttachment> findByTask_Id(Long taskId);
    void deleteByTask(Task task);
}
