package com.elice.ai_zy.ai.service;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.dto.AIChatResponse;
import com.elice.ai_zy.ai.entity.AIChat;
import com.nimbusds.jwt.JWT;
import org.springframework.security.oauth2.jwt.Jwt;

public interface AIChatService {

    AIChatResponse getAIChat(AIChatRequest aiChatRequest, Jwt jwt);
    AIChat saveAIChat(AIChatRequest aiChatRequest, AIChat.Mode mode, String result);
}
