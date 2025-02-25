package com.elice.ai_zy.projects.dto;

import com.elice.ai_zy.global.tag.GlobalTag;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
public class ProjectSelectAllDto {
    private String id;

    private String title;

    private String description;

    private GlobalTag tag;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime deletedAt;

    private String ownerId;

    private Set<String> attendeeIds;

    private Set<String> attendeeNames;
}
