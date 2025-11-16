package com.example.rag.repository;

import com.example.rag.model.Comment;
import com.example.rag.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long>  {
    List<Comment> findByTask(Task task);

}
