package com.elice.ai_zy.projects.service.impl;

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
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRoleRepository userRoleRepository;
    private final ProjectDtoConverter projectDtoConverter;
    private final InviteService inviteService;

    public ProjectServiceImpl(ProjectRepository projectRepository, UserRoleRepository userRoleRepository, ProjectDtoConverter projectDtoConverter, InviteService inviteService) {
        this.projectRepository = projectRepository;
        this.userRoleRepository = userRoleRepository;
        this.projectDtoConverter = projectDtoConverter;
        this.inviteService = inviteService;
    }

    @Transactional
    @Override
    public ResponseEntity<?> postProject(ProjectPostDto projectPostDto, Jwt jwt) throws MessagingException, UnsupportedEncodingException {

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
            for (String email : projectPostDto.getInvitedTeamMembers()) {
                inviteService.sendEmail(email, project.getId());
            }
        }
        return ResponseEntity.ok(200);
    }

    @Transactional
    @Override
    public ResponseEntity<?> updateProject(ProjectPostDto projectPostDto, String projectId) {

        Optional<Project> optionalProject = projectRepository.findById(projectId);

        if (optionalProject.isPresent()) {
            Project project = optionalProject.get();
            project.setTitle(projectPostDto.getTitle());
            project.setDescription(projectPostDto.getDescription());
            project.setTag(projectPostDto.getTag());

            projectRepository.save(project);

            return ResponseEntity.ok(200);
        } else {
            return ResponseEntity.badRequest().body("Project with ID " + projectId + " not found");
        }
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
            if (userRole.getRole() != Role.MANAGER)
            {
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
