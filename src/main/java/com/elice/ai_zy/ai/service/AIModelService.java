package com.elice.ai_zy.ai.service;

import com.elice.ai_zy.ai.dto.AIChatRequest;

public interface AIModelService {

    String generateSummaryFromProceedings(AIChatRequest aiChatRequest);
    String generateTodo(AIChatRequest aiChatRequest);

}
