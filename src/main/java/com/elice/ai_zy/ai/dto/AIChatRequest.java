package com.elice.ai_zy.ai.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Data
public class AIChatRequest {

    @NotNull
    private String mode;

    @NotNull
    private String projectId;

    @NotNull
    private String proceedingsId;

    private String rawCommand;

    @Builder
    public AIChatRequest(String mode, String projectId, String proceedingsId, String rawCommand) {
        this.mode = mode;
        this.projectId = projectId;
        this.proceedingsId = proceedingsId;
        this.rawCommand = rawCommand;
    }
}