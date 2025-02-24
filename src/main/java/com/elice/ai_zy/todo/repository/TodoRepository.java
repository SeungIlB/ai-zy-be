package com.elice.ai_zy.todo.repository;

import com.elice.ai_zy.todo.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TodoRepository extends JpaRepository<Todo, String> {
    Page<Todo> findByProjectId(String projectId, Pageable pageable);
    List<Todo> findAllByDeletedAtBefore(LocalDateTime cutoffDate);
}
