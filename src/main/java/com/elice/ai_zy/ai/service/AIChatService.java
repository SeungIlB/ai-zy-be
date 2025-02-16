package com.elice.ai_zy.ai.service;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.dto.AIChatResponse;

public interface AIChatService {

    AIChatResponse getAIChat(AIChatRequest aiChatRequest);
}
