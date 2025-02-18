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
    private String mode;

    @Schema(description = "프로젝트 아이디")
    @NotNull
    private String projectId;

    @Schema(description = "회의록 아이디")
    @NotNull
    private String proceedingsId;

    @Schema(description = "구제척인 코멘트")
    private String rawCommand;

    @Builder
    public AIChatRequest(String mode, String projectId, String proceedingsId, String rawCommand) {
        this.mode = mode;
        this.projectId = projectId;
        this.proceedingsId = proceedingsId;
        this.rawCommand = rawCommand;
    }
}