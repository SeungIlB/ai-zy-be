package com.elice.ai_zy.projects.service.impl;

import ch.qos.logback.classic.Logger;
import com.elice.ai_zy.invite.service.InviteService;
import com.elice.ai_zy.projects.converter.ProjectDtoConverter;
import com.elice.ai_zy.projects.dto.ProjectPostDto;
import com.elice.ai_zy.projects.dto.ProjectResponseDto;
import com.elice.ai_zy.projects.dto.ProjectSelectAllDto;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.repository.ProjectRepository;
import com.elice.ai_zy.projects.service.ProjectService;
import com.elice.ai_zy.user.entity.Role;
import com.elice.ai_zy.user.entity.UserRole;
import com.elice.ai_zy.user.repository.UserRoleRepository;
import jakarta.mail.MessagingException;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.UnsupportedEncodingException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRoleRepository userRoleRepository;
    private final ProjectDtoConverter projectDtoConverter;
    private final InviteService inviteService;
    Logger log;

    public ProjectServiceImpl(ProjectRepository projectRepository, UserRoleRepository userRoleRepository, ProjectDtoConverter projectDtoConverter, InviteService inviteService) {
        this.projectRepository = projectRepository;
        this.userRoleRepository = userRoleRepository;
        this.projectDtoConverter = projectDtoConverter;
        this.inviteService = inviteService;
    }

    @Transactional
    @Override
    public ResponseEntity<?> postProject(ProjectPostDto projectPostDto, Jwt jwt) throws MessagingException, UnsupportedEncodingException {
        System.out.println("-------------------------------------------------------------");
        System.out.println(Instant.now());
        System.out.println("-------------------------------------------------------------");

        Project project = new Project();

        project.setId(UUID.randomUUID().toString());
        project.setTitle(projectPostDto.getTitle());
        project.setDescription(projectPostDto.getDescription());
        project.setTag(projectPostDto.getTag());
        project = projectRepository.save(project);

        UserRole userRole = new UserRole();
        userRole.setProject(project);
        userRole.setAuth0Id(jwt.getSubject());
        userRole.setRole(Role.MANAGER);
        userRoleRepository.save(userRole);

        if (projectPostDto.getInvitedTeamMembers() != null && !projectPostDto.getInvitedTeamMembers().isEmpty()) {
            Project finalProject = project;
            CompletableFuture.runAsync(() -> {
                projectPostDto.getInvitedTeamMembers().parallelStream()
                        .forEach(email -> {
                            try {
                                inviteService.sendEmailAsync(email, finalProject.getId());
                            } catch (Exception e) {
                                log.error("Failed to send invitation email to {}: {}", email, e.getMessage());
                            }
                        });
            });
        }

        System.out.println("-------------------------------------------------------------");
        System.out.println(Instant.now());
        System.out.println("-------------------------------------------------------------");
        return ResponseEntity.ok(200);
    }

    @Transactional
    @Override
    public ResponseEntity<?> updateProject(ProjectPostDto projectPostDto, String projectId) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("해당 프로젝트를 찾을 수 없습니다."));

        project.setTitle(projectPostDto.getTitle());
        project.setDescription(projectPostDto.getDescription());
        project.setTag(projectPostDto.getTag());

        projectRepository.save(project);

        return ResponseEntity.ok(200);
    }

    @Override
    public ProjectResponseDto selectAllProject(String userId, int page) {
        List<UserRole> userRoles = userRoleRepository.findByAuth0Id(userId);

        List<String> projectIds = userRoles.stream()
                .map(userRole -> userRole.getProject().getId())
                .distinct()
                .collect(Collectors.toList());

        PageRequest pageRequest = PageRequest.of(page, 7, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Project> projectsPage = projectRepository.findAllByIdIn(projectIds, pageRequest);

        ProjectResponseDto responseDto = new ProjectResponseDto();

        List<ProjectSelectAllDto> content = projectsPage.getContent().stream()
                .map(projectDtoConverter::convertToAllDto)
                .collect(Collectors.toList());

        responseDto.setContent(content);

        return responseDto;
    }

  /*  @Override
    public ProjectDetailResponseDto detailViewProject(String projectId) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("프로젝트를 찾지 못하였습니다."));

        ProjectDetailResponseDto responseDto = projectDtoConverter.convertToDetailDto(project);

        return responseDto;
    }
   */

    @Transactional
    @Override
    public ResponseEntity<?> deleteProject(String projectId, String userId) {
        try{
            UserRole userRole = userRoleRepository.findByAuth0IdAndProjectId(userId, projectId)
                            .orElseThrow(() -> new IllegalArgumentException("해당 프로젝트에 소속이 된 유저를 찾지 못하였습니다."));

            if (userRole.getRole() != Role.MANAGER) {
                return ResponseEntity.badRequest().body("프로젝트 삭제 권한이 없습니다.");
            }

            Project project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new IllegalArgumentException("해당 프로젝트를 찾을 수 없습니다."));

            project.setDeletedAt(LocalDateTime.now());

            return ResponseEntity.ok(200);
        }catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.badRequest().body("프로젝트 삭제에 실패하였습니다.");
        }
    }
}
