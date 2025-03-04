package com.elice.ai_zy.ai.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class AIChatResponse {

    @Schema(description = "AI Chat 답변")
    private String response;

    @Schema(description = "생성 일시")
    private LocalDateTime createdAt;

    @Builder
    public AIChatResponse(String response, LocalDateTime createdAt) {
        this.response = response;
        this.createdAt = createdAt;
    }
}