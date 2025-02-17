package com.elice.ai_zy.projects.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
public class ProjectDetailResponseDto {
    private String id;
    private String title;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String ownerId;
    private Set<String> attendeeIds;
    private Set<String> attendeeNames;
}
