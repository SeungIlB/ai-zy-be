package com.elice.ai_zy.proceedings.repository;

import com.elice.ai_zy.proceedings.entity.Proceedings;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ProceedingsRepository extends JpaRepository<Proceedings, String> {
    Page<Proceedings> findByProjectId(String projectId, Pageable pageable);
    List<Proceedings> findAllByDeletedAtBefore(LocalDateTime cutoffDate);
}