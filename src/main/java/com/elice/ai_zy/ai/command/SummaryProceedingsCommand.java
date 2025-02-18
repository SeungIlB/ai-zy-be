package com.elice.ai_zy.ai.command;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.entity.AIChat;
import com.elice.ai_zy.ai.service.AIChatService;
import com.elice.ai_zy.ai.service.impl.AIChatServiceImpl;

public class SummaryProceedingsCommand implements AIChatCommand {

    private final AIChatService aiChatService;

    public SummaryProceedingsCommand(AIChatServiceImpl aiChatService) {
        this.aiChatService = aiChatService;
    }

    @Override
    public AIChat execute(AIChatRequest aiChatRequest) {
        String result = aiChatService.generateSummaryFromProceedings(aiChatRequest);
        return aiChatService.saveAIChat(aiChatRequest, AIChat.Mode.SUMMARY, result);
    }
}
