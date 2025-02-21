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
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.service.ProceedingsService;
import com.nimbusds.jwt.JWT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;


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

        AIChat.Mode mode;

        try {
            mode = AIChat.Mode.valueOf(aiChatRequest.getMode().toUpperCase());
        } catch (CustomException e) {
            log.error("Invalid mode : {}", aiChatRequest.getMode());
            throw new CustomException(ErrorType.AI_CHAT_INVALID_MODE);
        }

        AIChatCommand command = aiChatCommandFactory.getCommand(mode);
        if(command == null){
            log.error("Invalid mode : {}", aiChatRequest.getMode());
            throw new CustomException(ErrorType.AI_CHAT_INVALID_MODE);
        }

        String result = command.execute(aiChatRequest, jwt);

        AIChat savedAIChat = saveAIChat(aiChatRequest, mode, result);

        return AIChatResponse.builder()
                .response(savedAIChat.getResponse())
                .createdAt(savedAIChat.getCreatedAt())
                .build();
    }


    @Transactional
    public AIChat saveAIChat(AIChatRequest aiChatRequest, AIChat.Mode mode, String result){

        return aiChatRepository.save(AIChat.builder()
                .mode(mode)
                .rawCommand(aiChatRequest.getRawCommand())
                .response(result)
                .build());
    }
}
