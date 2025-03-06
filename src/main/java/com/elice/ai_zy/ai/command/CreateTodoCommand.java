package com.elice.ai_zy.ai.command;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.entity.AIChat;
import com.elice.ai_zy.ai.service.AICreateTodoService;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.concurrent.CompletableFuture;

@AICommand(AIChat.Action.CREATE_TODO)
public class CreateTodoCommand implements AIChatCommand {

    private final AICreateTodoService aiCreateTodoService;

    public CreateTodoCommand(AICreateTodoService aiCreateTodoService) {
        this.aiCreateTodoService = aiCreateTodoService;
    }

    @Override
    public CompletableFuture<String> execute(AIChatRequest aiChatRequest, Jwt jwt) {
        return aiCreateTodoService.generateTodo(aiChatRequest, jwt);
    }
}