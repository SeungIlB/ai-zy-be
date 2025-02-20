package com.elice.ai_zy.ai.command;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.entity.AIChat;
import com.elice.ai_zy.ai.service.AIChatService;
import com.elice.ai_zy.ai.service.AIModelService;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
public class CreateTodoCommand implements AIChatCommand {

    private final AIModelService aiModelService;

    public CreateTodoCommand(AIModelService aiModelService) {
        this.aiModelService = aiModelService;
    }

    @Override
    public String execute(AIChatRequest aiChatRequest) {
        return aiModelService.generateSummaryFromProceedings(aiChatRequest);
    }
}