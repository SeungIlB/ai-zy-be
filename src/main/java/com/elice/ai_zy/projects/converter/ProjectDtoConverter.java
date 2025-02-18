package com.elice.ai_zy.projects.converter;

import com.elice.ai_zy.projects.dto.ProjectDetailResponseDto;
import com.elice.ai_zy.projects.dto.ProjectResponseDto;
import com.elice.ai_zy.projects.entity.Project;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ProjectDtoConverter {
    public ProjectResponseDto convertToBasicDto(Project project) {
        ProjectResponseDto dto = new ProjectResponseDto();
        dto.setId(project.getId());
        dto.setTitle(project.getTitle());
        dto.setDescription(project.getDescription());
        dto.setTag(project.getTag());
        dto.setCreatedAt(project.getCreatedAt());
        dto.setUpdatedAt(project.getUpdatedAt());
        dto.setDeletedAt(project.getDeletedAt());
        return dto;
    }

    public ProjectDetailResponseDto convertToDetailDto(Optional<Project> project) {
        ProjectDetailResponseDto dto = new ProjectDetailResponseDto();
        dto.setId(project.get().getId());
        dto.setTitle(project.get().getTitle());
        dto.setCreatedAt(project.get().getCreatedAt());
        dto.setUpdatedAt(project.get().getUpdatedAt());
        return dto;
    }
}
