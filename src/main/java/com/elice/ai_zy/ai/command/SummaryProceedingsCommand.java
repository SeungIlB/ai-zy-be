package com.elice.ai_zy.ai.command;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.entity.AIChat;
import com.elice.ai_zy.ai.service.AISummaryProceedingsService;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.concurrent.CompletableFuture;

@AICommand(AIChat.Action.SUMMARY_PROCEEDINGS)
public class SummaryProceedingsCommand implements AIChatCommand {

    private final AISummaryProceedingsService aiSummaryProceedingsService;

    public SummaryProceedingsCommand(AISummaryProceedingsService aiSummaryProceedingsService) {
        this.aiSummaryProceedingsService = aiSummaryProceedingsService;
    }

    @Override
    public CompletableFuture<String> execute(AIChatRequest aiChatRequest, Jwt jwt) {
        return aiSummaryProceedingsService.generateSummaryFromProceedings(aiChatRequest, jwt);
    }

    public CompletableFuture<String> executeTest(AIChatRequest aiChatRequest, Jwt jwt) {
        return aiSummaryProceedingsService.generateSummaryFromProceedings(aiChatRequest, jwt);
    }


}