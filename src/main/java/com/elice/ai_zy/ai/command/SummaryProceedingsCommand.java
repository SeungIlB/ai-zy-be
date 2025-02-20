package com.elice.ai_zy.ai.command;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.service.AIModelService;
import org.springframework.stereotype.Component;

@Component
public class SummaryProceedingsCommand implements AIChatCommand {

    private final AIModelService aiModelService;

    public SummaryProceedingsCommand(AIModelService aiModelService) {
        this.aiModelService = aiModelService;
    }

    @Override
    public String execute(AIChatRequest aiChatRequest) {
        return aiModelService.generateSummaryFromProceedings(aiChatRequest);
    }
}