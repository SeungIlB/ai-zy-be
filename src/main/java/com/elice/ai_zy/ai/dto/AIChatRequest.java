package com.elice.ai_zy.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Data
public class AIChatRequest {

    @Schema(description = "summary 또는 create")
    @NotNull
    private String action;

    @Schema(description = "프로젝트 아이디")
    @NotNull
    private String projectId;

    @Schema(description = "회의록의 id 혹은 투두 태그", example = "{docId} or 미팅")
    @NotNull
    private String tag;

    @Schema(description = "구제척인 코멘트")
    @NotNull
    private String rawCommand;

    @Builder
    public AIChatRequest(String action, String projectId, String tag, String rawCommand) {
        this.action = action;
        this.projectId = projectId;
        this.tag = tag;
        this.rawCommand = rawCommand;
    }
}