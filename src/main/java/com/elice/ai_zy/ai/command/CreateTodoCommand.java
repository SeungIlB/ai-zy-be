package com.elice.ai_zy.ai.command;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.entity.AIChat;
import com.elice.ai_zy.ai.service.AIChatService;
import com.elice.ai_zy.ai.service.AIModelService;
import com.nimbusds.jwt.JWT;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@AICommand(AIChat.Action.CREATE_TODO)
public class CreateTodoCommand implements AIChatCommand {

    private final AIModelService aiModelService;

    public CreateTodoCommand(AIModelService aiModelService) {
        this.aiModelService = aiModelService;
    }

    @Override
    public String execute(AIChatRequest aiChatRequest, Jwt jwt) {
        return aiModelService.generateTodo(aiChatRequest, jwt);
    }
}