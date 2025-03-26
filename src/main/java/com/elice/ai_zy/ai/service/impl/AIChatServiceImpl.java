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
import org.springframework.transaction.annotation.Propagation;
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

    @Override
    public CompletableFuture<AIChatResponse> getAIChat(AIChatRequest aiChatRequest, Jwt jwt) {

        AIChat.Action action = AIChat.Action.fromString(aiChatRequest.getAction());

        AIChatCommand command = aiChatCommandFactory.getCommand(action);

        if(command == null)
            throw new CustomException(ErrorType.AI_CHAT_INVALID_ACTION);

        return CompletableFuture.supplyAsync(() -> {
            try {
                String result = command.execute(aiChatRequest, jwt).join(); // 비동기 결과 기다림
                log.info("AI 응답 결과 : {} ", result);
                AIChat savedAIChat = saveAIChat(aiChatRequest, action, result);
                return AIChatResponse.builder()
                        .createdAt(savedAIChat.getCreatedAt())
                        .response(savedAIChat.getResponse())
                        .build();
            } catch (CompletionException ce) {
                log.error("AI Chat 실행 중 CompletionException 발생", ce.getCause());
                throw new CustomException(ErrorType.AI_CHAT_INTERNAL_SERVER_ERROR);
            }
            catch (Exception ex) {
                log.error("AI Chat 실행 중 오류 발생", ex);
                throw new CustomException(ErrorType.AI_CHAT_INTERNAL_SERVER_ERROR);
            }
        });
    }


    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AIChat saveAIChat(AIChatRequest aiChatRequest, AIChat.Action action, String result){

        return aiChatRepository.save(AIChat.builder()
                .action(action)
                .rawCommand(aiChatRequest.getRawCommand())
                .response(result)
                .build());
    }
}
