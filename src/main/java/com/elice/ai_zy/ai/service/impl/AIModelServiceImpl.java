package com.elice.ai_zy.ai.service.impl;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.service.AIModelService;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.service.ReadProceedingsService;
import com.elice.ai_zy.todo.dto.CreateTodoDTO;
import com.elice.ai_zy.todo.dto.State;
import com.elice.ai_zy.todo.service.CreateAndUpdateTodoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class AIModelServiceImpl implements AIModelService {

    private final OpenAiChatModel openAiChatModel;
    private final ReadProceedingsService readProceedingsService;
    private final CreateAndUpdateTodoService createAndUpdateTodoService;

    public AIModelServiceImpl(
            OpenAiChatModel openAiChatModel,
            CreateAndUpdateTodoService createAndUpdateTodoService,
            ReadProceedingsService readProceedingsService
    ) {
        this.openAiChatModel = openAiChatModel;
        this.readProceedingsService = readProceedingsService;
        this.createAndUpdateTodoService = createAndUpdateTodoService;
    }


    public String generateSummaryFromProceedings(AIChatRequest aiChatRequest, Jwt jwt){

        try {
            Proceedings proceedings = readProceedingsService.readProceedingById(aiChatRequest.getProjectId(), aiChatRequest.getTag(), jwt);

            String promptText = """
                    당신은 스마트한 AI 비서입니다.
                    아래 회의록을 분석하고, **중요한 내용만 간결하게 요약**해주세요.
                    
                    요약 규칙\s
                    - 중요한 논의 사항과 결론을 중심으로 정리
                    - 필요 없는 정보는 생략
                    - 이해하기 쉽게 문장으로 정리

                    📌 [회의 요약]
                    - 주요 논의 사항:\s
                    - 결정된 사항:\s
                    - 추가 논의가 필요한 항목:\s
                    \s
                    회의록:
                    %s
            """.formatted(proceedings.getContents());

            Prompt prompt = new Prompt(promptText);

            return openAiChatModel.call(prompt).getResult().getOutput().getText();
        } catch (CustomException e) {
            log.error("AI Chat Error : {}", e.getMessage());
            throw new CustomException(ErrorType.AI_CHAT_ERROR);
        }
    }

    public String generateTodo(AIChatRequest aiChatRequest, Jwt jwt) {
        try {
            String response = ChatClient.create(openAiChatModel)
                    .prompt("다음 입력에서 할일(todo)을 추출해줘." + aiChatRequest.getRawCommand() +
                            " (출력 형식: 할 일만 간단하게, 예시: 디자인 회의)")
                    .call()
                    .chatResponse()
                    .getResult()
                    .getOutput()
                    .getText();

            log.info("chat response {}", response);
            saveTodoFromAIResponse(aiChatRequest, response, jwt);

            return response;
        } catch (CustomException e) {
            log.error("AI Chat Error : {}", e.getMessage());
            throw new CustomException(ErrorType.AI_CHAT_ERROR);
        }

    }

    private void saveTodoFromAIResponse(AIChatRequest aiChatRequest, String response, Jwt jwt) {
        try {
            CreateTodoDTO createTodoDTO = CreateTodoDTO.builder()
                    .title(response)
                    .state(State.valueOf(aiChatRequest.getTag()))
                    .createdAt(LocalDateTime.now())
                    .build();


            // Todo 저장 로직 실행
            createAndUpdateTodoService.createTodo(createTodoDTO, aiChatRequest.getProjectId(), jwt);

        } catch (Exception e) {
            log.error("할 일 저장 중 오류 발생", e);
            throw new CustomException(ErrorType.TODO_SAVE_FAILED);
        }
    }
}
