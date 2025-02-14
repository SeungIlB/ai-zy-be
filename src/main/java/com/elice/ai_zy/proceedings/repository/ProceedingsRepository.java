package com.elice.ai_zy.proceedings.repository;

import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.projects.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProceedingsRepository extends JpaRepository<Proceedings, String> {
    List<Proceedings> findByProjectId(String projectId);
}