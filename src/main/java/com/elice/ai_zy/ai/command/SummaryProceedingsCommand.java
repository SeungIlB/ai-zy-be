package com.elice.ai_zy.ai.command;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.entity.AIChat;
import com.elice.ai_zy.ai.service.AIModelService;
import com.nimbusds.jwt.JWT;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@AICommand(AIChat.Action.SUMMARY_PROCEEDINGS)
public class SummaryProceedingsCommand implements AIChatCommand {

    private final AIModelService aiModelService;

    public SummaryProceedingsCommand(AIModelService aiModelService) {
        this.aiModelService = aiModelService;
    }

    @Override
    public String execute(AIChatRequest aiChatRequest, Jwt jwt) {
        return aiModelService.generateSummaryFromProceedings(aiChatRequest, jwt);
    }
}