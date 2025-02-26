package com.elice.ai_zy.projects.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ProjectResponseDto {
    List<ProjectSelectAllDto> content;
}
