package com.elice.ai_zy.ai.service;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.concurrent.CompletableFuture;

public interface AISummaryProceedingsService {
    CompletableFuture<String> generateSummaryFromProceedings(AIChatRequest aiChatRequest, Jwt jwt);
}
