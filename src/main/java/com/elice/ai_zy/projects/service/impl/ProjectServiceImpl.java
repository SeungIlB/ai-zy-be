package com.elice.ai_zy.projects.service.impl;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.invite.service.InviteService;
import com.elice.ai_zy.projects.converter.ProjectDtoConverter;
import com.elice.ai_zy.projects.dto.ProjectDetailResponseDto;
import com.elice.ai_zy.projects.dto.ProjectPostDto;
import com.elice.ai_zy.projects.dto.ProjectResponseDto;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.repository.ProjectRepository;
import com.elice.ai_zy.projects.service.ProjectService;
import com.elice.ai_zy.user.entity.Role;
import com.elice.ai_zy.user.entity.UserRole;
import com.elice.ai_zy.user.repository.UserRoleRepository;
import com.elice.ai_zy.user.service.UserService;
import jakarta.mail.MessagingException;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.UnsupportedEncodingException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserService userService;
    private final ProjectDtoConverter projectDtoConverter;
    private final InviteService inviteService;

    public ProjectServiceImpl(ProjectRepository projectRepository, UserRoleRepository userRoleRepository, UserService userService, ProjectDtoConverter projectDtoConverter, InviteService inviteService) {
        this.projectRepository = projectRepository;
        this.userRoleRepository = userRoleRepository;
        this.userService = userService;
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
    public Page<ProjectResponseDto> selectAllProject(String userId, int page) {

        List<UserRole> userRoles = userRoleRepository.findByAuth0Id(userId);

        List<String> projectIds = userRoles.stream()
                .map(userRole -> userRole.getProject().getId())
                .distinct()
                .collect(Collectors.toList());

        PageRequest pageRequest = PageRequest.of(page, 7, Sort.by(Sort.Order.desc("createdAt")));
        Page<Project> projects = projectRepository.findAllByIdIn(projectIds, pageRequest);

        return projects.map(project -> {
            ProjectResponseDto dto = projectDtoConverter.convertToBasicDto(project);

            String managerId = userRoleRepository.findAuth0IdByProjectIdAndRole(project.getId(), Role.MANAGER);
            dto.setOwnerId(managerId);

            Set<String> userIds = new HashSet<>(userRoleRepository.findAuth0IdByProjectId(project.getId()));
            dto.setAttendeeIds(userIds);

            Set<String> attendeeNames = userIds.stream().map(auth0Id -> {
                User auth0User = userService.findUserByAuth0Id(auth0Id);
                return auth0User.getName();
            }).collect(Collectors.toSet());
            dto.setAttendeeNames(attendeeNames);

            return dto;
        });
    }

    @Override
    public ProjectDetailResponseDto detailViewProject(String projectId) {
        Optional<Project> project = projectRepository.findById(projectId);
        String managerId = userRoleRepository.findAuth0IdByProjectIdAndRole(project.get().getId(), Role.MANAGER);

        ProjectDetailResponseDto responseDto = projectDtoConverter.convertToDetailDto(project);
        responseDto.setOwnerId(managerId);

        Set<String> userIds = new HashSet<>(userRoleRepository.findAuth0IdByProjectId(project.get().getId()));
        responseDto.setAttendeeIds(userIds);

        Set<String> attendeeNames = userIds.stream().map(auth0Id -> {
            User auth0User = userService.findUserByAuth0Id(auth0Id);
            return auth0User.getName();
        }).collect(Collectors.toSet());
        responseDto.setAttendeeNames(attendeeNames);

        return responseDto;
    }

    @Transactional
    @Override
    public ResponseEntity<?> deleteProject(String projectId) {
        try{
            projectRepository.deleteById(projectId);
            return ResponseEntity.ok(200);
        }catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.badRequest().body("프로젝트 삭제에 실패하였습니다.");
        }
    }
}
