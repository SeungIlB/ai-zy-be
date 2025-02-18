package com.elice.ai_zy.ai.service;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.dto.AIChatResponse;
import com.elice.ai_zy.ai.entity.AIChat;

public interface AIChatService {

    AIChatResponse getAIChat(AIChatRequest aiChatRequest);
    AIChat saveAIChat(AIChatRequest aiChatRequest, AIChat.Mode mode, String result);
    String generateSummaryFromProceedings(AIChatRequest aiChatRequest);
    String generateTodo(AIChatRequest aiChatRequest);
}
