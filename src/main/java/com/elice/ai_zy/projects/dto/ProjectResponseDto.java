package com.elice.ai_zy.projects.dto;

import com.elice.ai_zy.projects.entity.ProjectTag;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class ProjectResponseDto {
    List<ProjectSelectAllDto> content;
}
