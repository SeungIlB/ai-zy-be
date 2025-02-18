package com.elice.ai_zy.projects.service.impl;

import com.auth0.client.mgmt.ManagementAPI;
import com.auth0.exception.Auth0Exception;
import com.elice.ai_zy.projects.dto.ProjectDetailResponseDto;
import com.elice.ai_zy.projects.dto.ProjectPostDto;
import com.elice.ai_zy.projects.dto.ProjectResponseDto;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.repository.ProjectRepository;
import com.elice.ai_zy.projects.service.ProjectService;
import com.elice.ai_zy.user.entity.Role;
import com.elice.ai_zy.user.entity.UserRole;
import com.elice.ai_zy.user.repository.UserRoleRepository;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRoleRepository userRoleRepository;
    private final ManagementAPI managementAPI;

    public ProjectServiceImpl(ProjectRepository projectRepository, UserRoleRepository userRoleRepository, ManagementAPI managementAPI) {
        this.projectRepository = projectRepository;
        this.userRoleRepository = userRoleRepository;
        this.managementAPI = managementAPI;
    }

    @Override
    public ResponseEntity<?> postProject(ProjectPostDto projectPostDto, Jwt jwt) {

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

        return ResponseEntity.ok(200);
    }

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
            ProjectResponseDto dto = new ProjectResponseDto();
            dto.setId(project.getId());
            dto.setTitle(project.getTitle());
            dto.setDescription(project.getDescription());
            dto.setTag(project.getTag());
            dto.setCreatedAt(project.getCreatedAt());
            dto.setUpdatedAt(project.getUpdatedAt());
            dto.setDeletedAt(project.getDeletedAt());

            // Owner ID 설정
            String managerId = userRoleRepository.findAuth0IdByProjectIdAndRole(project.getId(), Role.MANAGER);
            dto.setOwnerId(managerId);

            // 참가자 ID 설정
            Set<String> userIds = new HashSet<>(userRoleRepository.findAuth0IdByProjectId(project.getId()));
            dto.setAttendeeIds(userIds);

            // 참가자 이름 설정
            Set<String> attendeeNames = userIds.stream().map(auth0Id -> {
                try {
                    com.auth0.json.mgmt.users.User auth0User =
                            managementAPI.users().get(auth0Id, null).execute().getBody();
                    return auth0User.getName();
                } catch (Auth0Exception e) {
                    throw new RuntimeException("Failed to fetch user info from Auth0", e);
                }
            }).collect(Collectors.toSet());
            dto.setAttendeeNames(attendeeNames);

            return dto;
        });
    }

    @Override
    public ProjectDetailResponseDto detailViewProject(String projectId) {
        Optional<Project> project = projectRepository.findById(projectId);
        String managerId = userRoleRepository.findAuth0IdByProjectIdAndRole(project.get().getId(), Role.MANAGER);
        ProjectDetailResponseDto responseDto = new ProjectDetailResponseDto();
        responseDto.setId(project.get().getId());
        responseDto.setTitle(project.get().getTitle());
        responseDto.setCreatedAt(project.get().getCreatedAt());
        responseDto.setUpdatedAt(project.get().getUpdatedAt());
        responseDto.setOwnerId(managerId);

        Set<String> userIds = new HashSet<>(userRoleRepository.findAuth0IdByProjectId(project.get().getId()));
        responseDto.setAttendeeIds(userIds);

        // 참가자 이름 설정
        Set<String> attendeeNames = userIds.stream().map(auth0Id -> {
            try {
                com.auth0.json.mgmt.users.User auth0User =
                        managementAPI.users().get(auth0Id, null).execute().getBody();
                return auth0User.getName();
            } catch (Auth0Exception e) {
                throw new RuntimeException("Failed to fetch user info from Auth0", e);
            }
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
