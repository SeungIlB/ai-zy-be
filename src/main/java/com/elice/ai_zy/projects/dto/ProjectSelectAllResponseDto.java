package com.elice.ai_zy.projects.dto;

import com.elice.ai_zy.projects.entity.ProjectTag;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
public class ProjectSelectAllResponseDto {

    private String id;

    private String title;

    private String description;

    private ProjectTag tag;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime deletedAt;

    private String ownerId;

    private Set<String> attendeeIds;

    private Set<String> attendeeNames;
}
