package com.elice.ai_zy.projects.converter;

import com.elice.ai_zy.projects.dto.ProjectSelectAllDto;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.user.entity.UserRole;
import com.elice.ai_zy.user.repository.UserRoleRepository;
import com.elice.ai_zy.user.service.UserService;
import com.elice.ai_zy.user.entity.Role;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ProjectDtoConverter {

    private final UserRoleRepository userRoleRepository;
    private final UserService userService;

    public ProjectDtoConverter(UserRoleRepository userRoleRepository, UserService userService) {
        this.userRoleRepository = userRoleRepository;
        this.userService = userService;
    }

    public ProjectSelectAllDto convertToAllDto(Project project) {
        String projectId = project.getId();
        ProjectSelectAllDto dto = convertToBasicDto(project);

        List<UserRole> userRoles = userRoleRepository.findUserRoleByProjectId(projectId);

        userRoles.stream()
                .filter(userRole -> userRole.getRole() == Role.MANAGER)
                .findFirst()
                .ifPresent(managerRole -> dto.setOwnerId(managerRole.getAuth0Id()));

        Set<String> userIds = userRoles.stream()
                .map(UserRole::getAuth0Id)
                .collect(Collectors.toSet());
        dto.setAttendeeIds(userIds);

        Set<String> attendeeNames = userIds.stream()
                .map(auth0Id -> userService.findUserByAuth0Id(auth0Id).getName())
                .collect(Collectors.toSet());
        dto.setAttendeeNames(attendeeNames);

        return dto;
    }

    private ProjectSelectAllDto convertToBasicDto(Project project) {
        ProjectSelectAllDto dto = new ProjectSelectAllDto();
        dto.setId(project.getId());
        dto.setTitle(project.getTitle());
        dto.setDescription(project.getDescription());
        dto.setTag(project.getTag());
        dto.setCreatedAt(project.getCreatedAt());
        dto.setUpdatedAt(project.getUpdatedAt());
        dto.setDeletedAt(project.getDeletedAt());
        return dto;
    }
/*
    public ProjectDetailResponseDto convertToDetailDto(Project project) {
        ProjectDetailResponseDto dto = convertToDetailBasicDto(project);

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
    }

    public ProjectDetailResponseDto convertToDetailBasicDto(Project project) {
        ProjectDetailResponseDto dto = new ProjectDetailResponseDto();
        dto.setId(project.getId());
        dto.setTitle(project.getTitle());
        dto.setCreatedAt(project.getCreatedAt());
        dto.setUpdatedAt(project.getUpdatedAt());
        return dto;
    }
*/
}
