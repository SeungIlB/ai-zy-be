package com.elice.ai_zy.projects.repository;

import com.elice.ai_zy.projects.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, String> {
    @Query("SELECT p FROM Project p WHERE p.id IN :ids AND p.deletedAt IS NULL")
    Page<Project> findAllByIdIn(@Param("ids") List<String> projectIds, Pageable pageable);

    @Query("SELECT p FROM Project p WHERE p.id IN :ids AND p.deletedAt IS NULL")
    List<Project> findAllById(@Param("ids") List<String> projectIds);
}