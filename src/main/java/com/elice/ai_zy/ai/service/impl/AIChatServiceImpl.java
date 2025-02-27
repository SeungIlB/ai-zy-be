package com.elice.ai_zy.ai.service.impl;


import com.elice.ai_zy.ai.command.AIChatCommand;
import com.elice.ai_zy.ai.command.AIChatCommandFactory;
import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.dto.AIChatResponse;
import com.elice.ai_zy.ai.entity.AIChat;
import com.elice.ai_zy.ai.repository.AIChatRepository;
import com.elice.ai_zy.ai.service.AIChatService;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;


@Slf4j
@Service
public class AIChatServiceImpl implements AIChatService {

    private final AIChatRepository aiChatRepository;
    private final AIChatCommandFactory aiChatCommandFactory;


    public AIChatServiceImpl(
            AIChatRepository aiChatRepository,
            AIChatCommandFactory aiChatCommandFactory
    ) {
        this.aiChatRepository = aiChatRepository;
        this.aiChatCommandFactory = aiChatCommandFactory;
    }


    public AIChatResponse getAIChat(AIChatRequest aiChatRequest, Jwt jwt) {

        AIChat.Action action = Arrays.stream(AIChat.Action.values())
                .filter(m -> m.name().equalsIgnoreCase(aiChatRequest.getAction()))
               .findFirst()
                .orElseThrow(() -> new CustomException(ErrorType.AI_CHAT_INVALID_ACTION));

        AIChatCommand command = aiChatCommandFactory.getCommand(action);

        if(command == null)
            throw new CustomException(ErrorType.AI_CHAT_INVALID_ACTION);

        String result = command.execute(aiChatRequest, jwt);

        AIChat savedAIChat = saveAIChat(aiChatRequest, action, result);

        return AIChatResponse.builder()
                .createdAt(savedAIChat.getCreatedAt())
                .response(savedAIChat.getResponse())
                .build();
    }


    @Transactional
    public AIChat saveAIChat(AIChatRequest aiChatRequest, AIChat.Action action, String result){

        return aiChatRepository.save(AIChat.builder()
                .action(action)
                .rawCommand(aiChatRequest.getRawCommand())
                .response(result)
                .build());
    }
}
