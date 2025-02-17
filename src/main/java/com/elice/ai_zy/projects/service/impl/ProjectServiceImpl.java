package com.elice.ai_zy.projects.service.impl;

import com.elice.ai_zy.global.exception.ProjectValidationException;
import com.elice.ai_zy.projects.dto.ProjectPostDto;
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

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRoleRepository userRoleRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, UserRoleRepository userRoleRepository) {
        this.projectRepository = projectRepository;
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    public ResponseEntity<?> postProject(ProjectPostDto projectPostDto) {

        Project project = new Project();

        project.setTitle(projectPostDto.getTitle());
        project.setDescription(projectPostDto.getDescription());
        project.setTag(projectPostDto.getTag());
        projectRepository.save(project);

        UserRole userRole = new UserRole();
        userRole.setProject(project);
        userRole.setAuth0Id("123456789123456789");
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
    public Page<Project> selectAllProject(String userId, int page) {

        List<UserRole> userRoles = userRoleRepository.findByAuth0Id(userId);

        List<String> projectIds = userRoles.stream()
                .map(userRole -> userRole.getProject().getId())
                .distinct()
                .collect(Collectors.toList());

        PageRequest pageRequest = PageRequest.of(page, 10, Sort.by(Sort.Order.desc("createdAt")));

        return projectRepository.findAllByIdIn(projectIds, pageRequest);
    }

    @Override
    public Optional<Project> detailViewProject(String projectId) {
        return projectRepository.findById(projectId);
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
