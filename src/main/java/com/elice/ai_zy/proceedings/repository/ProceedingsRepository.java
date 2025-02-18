package com.elice.ai_zy.proceedings.repository;

import com.elice.ai_zy.proceedings.entity.Proceedings;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProceedingsRepository extends JpaRepository<Proceedings, String> {
    Page<Proceedings> findByProjectId(String projectId, Pageable pageable);
}