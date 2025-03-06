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
import org.springframework.dao.DataAccessException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;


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


//    @Override
//    public AIChatResponse getAIChat(AIChatRequest aiChatRequest, Jwt jwt) {
//
//        AIChat.Action action = AIChat.Action.fromString(aiChatRequest.getAction());
//
//        AIChatCommand command = aiChatCommandFactory.getCommand(action);
//
//        if(command == null)
//            throw new CustomException(ErrorType.AI_CHAT_INVALID_ACTION);
//
//        String result = command.execute(aiChatRequest, jwt);
//
//        AIChat savedAIChat = saveAIChat(aiChatRequest, action, result);
//
//        return AIChatResponse.builder()
//                .createdAt(savedAIChat.getCreatedAt())
//                .response(savedAIChat.getResponse())
//                .build();
//    }

    @Override
    public CompletableFuture<AIChatResponse> getAIChat(AIChatRequest aiChatRequest, Jwt jwt) {

        AIChat.Action action = AIChat.Action.fromString(aiChatRequest.getAction());

        AIChatCommand command = aiChatCommandFactory.getCommand(action);

        if(command == null)
            throw new CustomException(ErrorType.AI_CHAT_INVALID_ACTION);

        return CompletableFuture.supplyAsync(() -> {
            try {
                String result = command.execute(aiChatRequest, jwt).join(); // 비동기 결과 기다림
                AIChat savedAIChat = saveAIChat(aiChatRequest, action, result);
                return AIChatResponse.builder()
                        .createdAt(savedAIChat.getCreatedAt())
                        .response(savedAIChat.getResponse())
                        .build();
            } catch (Exception ex) {
                // 예외를 직접 던지도록 수정
                throw new CompletionException(new DataAccessException("DB 저장 실패", ex) {});
            }
        });
    }


    @Override
    @Transactional
    public AIChat saveAIChat(AIChatRequest aiChatRequest, AIChat.Action action, String result){

        return aiChatRepository.save(AIChat.builder()
                .action(action)
                .rawCommand(aiChatRequest.getRawCommand())
                .response(result)
                .build());
    }
}
