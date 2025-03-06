package com.elice.ai_zy.ai.service.impl;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.service.AICreateTodoService;
import com.elice.ai_zy.ai.service.AISummaryProceedingsService;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.service.ReadProceedingsService;
import com.elice.ai_zy.todo.service.CreateAndUpdateTodoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class AISummaryProceedingsServiceImpl implements AISummaryProceedingsService {

    private final OpenAiChatModel openAiChatModel;
    private final ReadProceedingsService readProceedingsService;

    public AISummaryProceedingsServiceImpl(OpenAiChatModel openAiChatModel, ReadProceedingsService readProceedingsService) {
        this.openAiChatModel = openAiChatModel;
        this.readProceedingsService = readProceedingsService;
    }


    @Retryable(
            value = { RuntimeException.class }, // 재시도할 예외 타입 지정
            maxAttempts = 3,                     // 최대 재시도 횟수
            backoff = @Backoff(delay = 2000)      // 재시도 간격 (2초)
    )
    @Async
    @Override
    public CompletableFuture<String> generateSummaryFromProceedings(AIChatRequest aiChatRequest, Jwt jwt){

        Proceedings proceedings = readProceedingsService.readProceedingById(aiChatRequest.getProjectId(), aiChatRequest.getTag(), jwt);
        Prompt prompt = getProceedingsPrompt(proceedings, aiChatRequest.getRawCommand());
        String result = openAiChatModel.call(prompt).getResult().getOutput().getText();
        return CompletableFuture.completedFuture(result);
    }


    //모든 재시도 실패 시 실행되는 로직
    @Recover
    public CompletableFuture<String> recover(RuntimeException e, AIChatRequest aiChatRequest, Jwt jwt) {
        return CompletableFuture.completedFuture("회의록 요약을 실패했습니다. 다시 시도해주세요.");
    }

    private static Prompt getProceedingsPrompt(Proceedings proceedings, String rawCommand) {
        String promptText = """
                    당신은 스마트한 AI 비서입니다.
                    아래 회의록을 분석하고, **중요한 내용만 간결하게 100자 이내로 요약**해주세요.
                    
                    요약 규칙\s
                    - 중요한 논의 사항과 결론을 중심으로 정리
                    - 필요 없는 정보는 생략
                    - 이해하기 쉽게 "문장"으로 정리
                    - 추가 요구사항이 있다면 해당 내용을 적용해서 회의록을 요약
                    - 추가 요구사항이 회의록 요약과 관련이 없는 내용이라면 무시
                    
                    추가 요구사항:
                    %s
                    
                    [회의록 요약]
                    - 주요 논의 사항
                    - 결정된 사항
                    - 추가 논의가 필요한 항목
                    
                    위와 같은 형식으로 작성해주세요.

                    회의록:
                    %s
            """.formatted(rawCommand, proceedings.getContents());
        return new Prompt(promptText);
    }
}
