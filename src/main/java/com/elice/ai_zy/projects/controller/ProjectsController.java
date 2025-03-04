package com.elice.ai_zy.projects.controller;

import com.elice.ai_zy.projects.dto.ProjectPostDto;
import com.elice.ai_zy.projects.dto.ProjectResponseDto;
import com.elice.ai_zy.projects.service.ProjectService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;


@RestController
@RequestMapping("/api/project")
public class ProjectsController {

    private final ProjectService projectService;

    public ProjectsController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    public ResponseEntity<?> postProject(@RequestBody @Valid ProjectPostDto projectPostDto, @AuthenticationPrincipal Jwt jwt) throws MessagingException, UnsupportedEncodingException {
        return projectService.postProject(projectPostDto, jwt);
    }

    @PutMapping("/{projectId}/permissions")
    public ResponseEntity<?> updateProject(@RequestBody @Valid ProjectPostDto projectPostDto, @PathVariable String projectId){
        return projectService.updateProject(projectPostDto, projectId);
    }

    @GetMapping
    public ResponseEntity<ProjectResponseDto> selectAllProject(@RequestParam("page") int page, @AuthenticationPrincipal Jwt jwt) {
        ProjectResponseDto projects = projectService.selectAllProject(jwt.getSubject(), page);
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/select")
    public ResponseEntity<ProjectResponseDto> selectAllNotPageProject(@AuthenticationPrincipal Jwt jwt) {
        ProjectResponseDto projects = projectService.selectAllProject(jwt.getSubject()  );
        return ResponseEntity.ok(projects);
    }

//    @GetMapping("/{projectId}")
//    public ResponseEntity<ProjectDetailResponseDto> detailedViewProject(@PathVariable String projectId){
//        return ResponseEntity.ok(projectService.detailViewProject(projectId));
//    }

    @PutMapping("/{projectId}")
    public ResponseEntity<?> deleteProject(@PathVariable String projectId, @AuthenticationPrincipal Jwt jwt){
        return projectService.deleteProject(projectId, jwt.getSubject());
    }
}
