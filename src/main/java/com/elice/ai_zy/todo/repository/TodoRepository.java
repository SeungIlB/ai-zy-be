package com.elice.ai_zy.todo.repository;

import com.elice.ai_zy.todo.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TodoRepository extends JpaRepository<Todo, String> {
    @Query("SELECT t FROM Todo t WHERE t.project.id = :projectId AND t.deletedAt IS NULL")
    Page<Todo> findByProjectIdAndDeletedAtIsNull(String projectId, Pageable pageable);
    List<Todo> findAllByDeletedAtBefore(LocalDateTime cutoffDate);
}
