package com.elice.ai_zy.ai.service.impl;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.service.AIModelService;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.service.ProceedingsService;
import com.elice.ai_zy.todo.dto.CreateTodoDTO;
import com.elice.ai_zy.todo.dto.State;
import com.elice.ai_zy.todo.entity.Todo;
import com.elice.ai_zy.todo.service.TodoService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jwt.JWT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.repository.query.Param;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class AIModelServicImpl implements AIModelService {

    private final OpenAiChatModel openAiChatModel;
    private final ProceedingsService proceeduresService;
    private final TodoService todoService;

    public AIModelServicImpl(
            OpenAiChatModel openAiChatModel,
            ProceedingsService proceeduresService,
            TodoService todoService
    ) {
        this.openAiChatModel = openAiChatModel;
        this.proceeduresService = proceeduresService;
        this.todoService = todoService;
    }


    public String generateSummaryFromProceedings(AIChatRequest aiChatRequest, Jwt jwt){

        try {
            Proceedings proceedings = proceeduresService.readProceedingById(aiChatRequest.getProjectId(), aiChatRequest.getTag(), jwt);
            String promptText = "다음 회의록 내용을 요약해줘. \n\n" + proceedings.getContents();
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
            todoService.createTodo(createTodoDTO, aiChatRequest.getProjectId(), jwt);

        } catch (Exception e) {
            log.error("할 일 저장 중 오류 발생", e);
            throw new CustomException(ErrorType.TODO_SAVE_FAILED);
        }
    }
}
