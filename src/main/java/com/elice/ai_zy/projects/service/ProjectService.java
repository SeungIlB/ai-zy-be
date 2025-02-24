package com.elice.ai_zy.projects.service;


import com.elice.ai_zy.projects.dto.ProjectDetailResponseDto;
import com.elice.ai_zy.projects.dto.ProjectPostDto;
import com.elice.ai_zy.projects.dto.ProjectResponseDto;
import com.elice.ai_zy.projects.entity.Project;
import jakarta.mail.MessagingException;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Optional;

public interface ProjectService {
    ResponseEntity<?> postProject(ProjectPostDto projectPostDto, Jwt jwt) throws MessagingException, UnsupportedEncodingException;
    ResponseEntity<?> updateProject(ProjectPostDto projectPostDto, String projectId);
    //Page<ProjectResponseDto> selectAllProject(String userId, int page);
    List<ProjectResponseDto> selectAllProject(String userId);
    ProjectDetailResponseDto detailViewProject(String projectId);
    ResponseEntity<?> deleteProject(String projectId);
}
