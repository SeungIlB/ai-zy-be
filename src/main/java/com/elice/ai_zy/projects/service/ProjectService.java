package com.elice.ai_zy.projects.service;


import com.elice.ai_zy.projects.dto.ProjectDetailResponseDto;
import com.elice.ai_zy.projects.dto.ProjectPostDto;
import com.elice.ai_zy.projects.dto.ProjectResponseDto;
import jakarta.mail.MessagingException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.io.UnsupportedEncodingException;

public interface ProjectService {
    ResponseEntity<?> postProject(ProjectPostDto projectPostDto, Jwt jwt) throws MessagingException, UnsupportedEncodingException;
    ResponseEntity<?> updateProject(ProjectPostDto projectPostDto, String projectId);
    //Page<ProjectResponseDto> selectAllProject(String userId, int page);
    ProjectResponseDto selectAllProject(String userId, int page);
    ProjectDetailResponseDto detailViewProject(String projectId);
    ResponseEntity<?> deleteProject(String projectId);
}
