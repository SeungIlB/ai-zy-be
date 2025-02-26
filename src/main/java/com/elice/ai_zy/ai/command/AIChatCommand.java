package com.elice.ai_zy.ai.command;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.entity.AIChat;
import com.nimbusds.jwt.JWT;
import org.springframework.security.oauth2.jwt.Jwt;


public interface AIChatCommand {
    String execute(AIChatRequest aiChatRequest, Jwt jwt);
}
