package com.elice.ai_zy.projects.repository;

import com.elice.ai_zy.projects.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, String> {
    Page<Project> findAllByIdIn(List<String> projectIds, Pageable pageable);
}
