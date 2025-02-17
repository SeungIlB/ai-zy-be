package com.elice.ai_zy.projects.service;


import com.elice.ai_zy.projects.dto.ProjectPostDto;
import com.elice.ai_zy.projects.dto.ProjectSelectAllResponseDto;
import com.elice.ai_zy.projects.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.data.domain.Pageable;
import java.util.Optional;

public interface ProjectService {
    ResponseEntity<?> postProject(ProjectPostDto projectPostDto, Jwt jwt);
    ResponseEntity<?> updateProject(ProjectPostDto projectPostDto, String projectId);
    Page<ProjectSelectAllResponseDto> selectAllProject(String userId, int page);
    Optional<Project> detailViewProject(String projectId);
    ResponseEntity<?> deleteProject(String projectId);
}
