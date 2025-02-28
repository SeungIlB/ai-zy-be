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
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.execution.ToolCallResultConverter;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

        Proceedings proceedings = readProceedingsService.readProceedingById(aiChatRequest.getProjectId(), aiChatRequest.getTag(), jwt);
        Prompt prompt = getProceedingsPrompt(proceedings);
        return openAiChatModel.call(prompt).getResult().getOutput().getText();
    }

    private static Prompt getProceedingsPrompt(Proceedings proceedings) {
        String promptText = """
                    당신은 스마트한 AI 비서입니다.
                    아래 회의록을 분석하고, **중요한 내용만 간결하게 100자 이내로 요약**해주세요.
                    
                    요약 규칙\s
                    - 중요한 논의 사항과 결론을 중심으로 정리
                    - 필요 없는 정보는 생략
                    - 이해하기 쉽게 "문장"으로 정리
                    
                    [회의록 요약]
                    - 주요 논의 사항
                    - 결정된 사항
                    - 추가 논의가 필요한 항목
                    
                    위와 같은 형식으로 작성해주세요.

                    회의록:
                    %s
            """.formatted(proceedings.getContents());
        return new Prompt(promptText);
    }

    public String generateTodo(AIChatRequest aiChatRequest, Jwt jwt) {

        String promptText = """
                    당신은 스마트한 AI 비서입니다.
                    다음 입력에서 할일(todo)을 추출해주세요.
                    
                    **할 일 추출 기준**
                    - 어떤 행위를 해야 하는지 포함 (예: ~하기, ~먹기, ~가기, ~준비하기 등)
                    - 특정 시간이 포함된 경우 시간 정보도 포함
                    - 명령문(~해라, ~하자, ~할까?)도 자연스럽게 변환
                    - 만약 할 일을 추출할 수 없다면 "할 일을 추출할 수 없음"이라고 답변
                    
                    [예시]
                    - 입력 : "오늘 저녁에 디자인팀 미팅"
                      출력 : "오늘 저녁 디자인팀 미팅하기"
                    - 입력 : "치킨 먹고 싶다"
                      출력 : "치킨 먹기"
                    - 입력 : "운동해야겠어"
                      출력 : "운동하기"
                    - 입력 : "나 배고파"
                      출력 : "할 일을 추출할 수 없음"

                    입력:
                    %s
            """.formatted(aiChatRequest.getRawCommand());

        String response = ChatClient.create(openAiChatModel)
                .prompt(promptText)
                .call()
                .chatResponse()
                .getResult()
                .getOutput()
                .getText();

        log.info("chat response {}", response);

        if (response.contains("할 일을 추출할 수 없음")) {
            return "할 일을 추출할 수 없습니다. 좀 더 자세하게 작성해주세요.";
        }

        saveTodoFromAIResponse(aiChatRequest, response, jwt);
        return "할일 '%s'가 추가되었습니다.".formatted(response);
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
