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

        try {
            Proceedings proceedings = readProceedingsService.readProceedingById(aiChatRequest.getProjectId(), aiChatRequest.getTag(), jwt);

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

            Prompt prompt = new Prompt(promptText);

            return openAiChatModel.call(prompt).getResult().getOutput().getText();
        } catch (CustomException e) {
            log.error("AI Chat Error : {}", e.getMessage());
            throw new CustomException(ErrorType.AI_CHAT_ERROR);
        }
    }

    public String generateTodo(AIChatRequest aiChatRequest, Jwt jwt) {

        String prompt = "다음 입력에서 할일(todo)을 추출해줘. 문장에 시간이 포함돼있다면 포함해서 한 문장으로 추출해줘." +
                "[예시]" + aiChatRequest.getRawCommand() +
                " (출력 형식: 할 일만 간단하게, 예시: 디자인 회의)";

        String promptText = """
                    당신은 스마트한 AI 비서입니다.
                    다음 입력에서 할일(todo)을 추출해주세요. 문장에 시간이 포함돼있다면 포함해서 한 문장으로 추출해주세요.
                    만약 할일을 추출할 수 없다면 "할 일을 추출할 수 없음"이라고 보내줘.
                    
                    [예시]
                    입력 : 오늘 저녁에 디자인팀 미팅 있음
                    출력 : 오늘 저녁 디자인팀 미팅하기

                    입력:
                    %s
            """.formatted(aiChatRequest.getRawCommand());


        try {
            String response = ChatClient.create(openAiChatModel)
                    .prompt(promptText)
                    .call()
                    .chatResponse()
                    .getResult()
                    .getOutput()
                    .getText();

            log.info("chat response {}", response);

            if (response.contains("할 일을 추출할 수 없음")) {
                return "할 일을 추출할 수 없습니다. 다시 시도해주세요.";
            }


            saveTodoFromAIResponse(aiChatRequest, response, jwt);
            return "할일 '%s'가 추가되었습니다.".formatted(response);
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

    public String generateTodoTest(AIChatRequest aiChatRequest, Jwt jwt) {
        // OpenAI 요청 생성
        ChatClient chatClient = ChatClient.create(openAiChatModel);

        ChatResponse response = chatClient.prompt(aiChatRequest.getRawCommand())
                .tools(extractTodoTool())// Function Calling 등록
                .call()
                .chatResponse();

        log.info("chatRespose : {}", response);

        Optional<AssistantMessage.ToolCall> toolCallResult = response.getResult()
                .getOutput()
                .getToolCalls()
                .stream()
                .filter(tc -> "extract_todo".equals(tc.name()))
                .findFirst();

        log.info("toolCallResult : {}", toolCallResult);

//        String extreactedTodo = toolCallResult.get().name();
//
//        if (toolCallResult.isEmpty() || toolCallResult.get().arguments().get("todo") == null) {
//            log.warn("할 일을 추출할 수 없음: {}", aiChatRequest.getRawCommand());
//            throw new CustomException(ErrorType.TODO_EXTRACTION_FAILED);
//        }
//
//        // Function 호출 결과 확인
//        Map<String, Object> functionResult = toolCallResult.get().arguments().("extract_todo");
//        if (functionResult == null || functionResult.get("todo") == null) {
//            log.warn("할 일을 추출할 수 없음: {}", aiChatRequest.getRawCommand());
//            throw new CustomException(ErrorType.TODO_EXTRACTION_FAILED);
//        }
//
//        String extractedTodo = functionResult.get("todo").toString();

         //할 일을 저장
//        saveTodoFromAIResponse(aiChatRequest, extractedTodo, jwt);
//        return "할일 '%s'가 추가되었습니다.".formatted(extractedTodo);
        return "";
    }

    /**
     * Function Calling 스펙 정의
     */
    private ToolDefinition extractTodoTool() {
        return ToolDefinition.builder()
                .name("extract_todo")
                .description("주어진 문장에서 할 일을 추출합니다.")
                .inputSchema("""
                {
                  "type": "object",
                  "properties": {
                    "todo": {
                      "type": ["string", "null"],
                      "description": "추출된 할 일. 추출할 수 없는 경우 null을 반환합니다."
                    }
                  },
                  "required": ["todo"]
                }
            """)
                .build();
    }


    /**
     * JSON 파싱 유틸리티
     */
    private JsonNode parseJson(String json) {
        try {
            return new ObjectMapper().readTree(json);
        } catch (JsonProcessingException e) {
            throw new CustomException(ErrorType.AI_CHAT_ERROR);
        }
    }
}
