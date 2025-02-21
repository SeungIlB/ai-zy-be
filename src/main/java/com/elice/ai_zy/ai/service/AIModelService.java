package com.elice.ai_zy.ai.service;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.nimbusds.jwt.JWT;
import org.springframework.security.oauth2.jwt.Jwt;

public interface AIModelService {

    String generateSummaryFromProceedings(AIChatRequest aiChatRequest);
    String generateTodo(AIChatRequest aiChatRequest, Jwt jwt);

}
