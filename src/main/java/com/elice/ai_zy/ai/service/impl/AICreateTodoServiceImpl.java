package com.elice.ai_zy.ai.service.impl;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.service.AICreateTodoService;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.todo.dto.CreateTodoDTO;
import com.elice.ai_zy.todo.dto.State;
import com.elice.ai_zy.todo.service.CreateAndUpdateTodoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class AICreateTodoServiceImpl implements AICreateTodoService {

    private final OpenAiChatModel openAiChatModel;
    private final CreateAndUpdateTodoService createAndUpdateTodoService;

    public AICreateTodoServiceImpl(
            OpenAiChatModel openAiChatModel,
            CreateAndUpdateTodoService createAndUpdateTodoService
    ) {
        this.openAiChatModel = openAiChatModel;
        this.createAndUpdateTodoService = createAndUpdateTodoService;
    }

    @Retryable(
            value = { RuntimeException.class }, // 재시도할 예외 타입 지정
            maxAttempts = 3,                     // 최대 재시도 횟수
            backoff = @Backoff(delay = 2000)      // 재시도 간격 (2초)
    )
    @Async
    @Override
    public CompletableFuture<String> generateTodo(AIChatRequest aiChatRequest, Jwt jwt) {

        Prompt prompt = getTodoPrompt(aiChatRequest);

        String response = ChatClient.create(openAiChatModel)
                .prompt(prompt)
                .call()
                .chatResponse()
                .getResult()
                .getOutput()
                .getText();

        log.info("Chat Response : {}", response);

        if (response.contains("할 일을 추출할 수 없음")) {
            return CompletableFuture.completedFuture("할일을 추출할 수 없습니다. 좀 더 자세하게 작성해주세요.");
        }

        saveTodoFromAIResponse(aiChatRequest, response, jwt);

        String result = "할일 '%s'가 추가되었습니다.".formatted(response);
        return CompletableFuture.completedFuture(result);
    }

    @Recover
    public CompletableFuture<String> recover(RuntimeException e, AIChatRequest aiChatRequest, Jwt jwt) {
        return CompletableFuture.completedFuture("할일 생성을 실패했습니다. 다시 시도해주세요.");
    }

    private static Prompt getTodoPrompt(AIChatRequest aiChatRequest){
        String promptText = """
                    당신은 스마트한 AI 비서입니다.
                    다음 입력에서 할일(todo)을 추출해주세요.
                    
                    **할 일 추출 기준**
                    - 어떤 행위를 해야 하는지 포함 (예: ~하기, ~먹기, ~가기, ~준비하기 등)
                    - 특정 시간이 포함된 경우 시간 정보도 포함
                    - 명령문(~해라, ~하자, ~할까?)도 자연스럽게 변환
                    - 만약 할 일을 추출할 수 없다면 "할 일을 추출할 수 없음"이라고 답변
                    
                    [예시]
                    - 입력 : 오늘 저녁에 디자인팀 미팅
                      출력 : 오늘 저녁 디자인팀 미팅하기
                    - 입력 : 치킨 먹고 싶다
                      출력 : 치킨 먹기
                    - 입력 : 운동해야겠어
                      출력 : 운동하기
                    - 입력 : 나 배고파
                      출력 : 할 일을 추출할 수 없음

                    입력:
                    %s
            """.formatted(aiChatRequest.getRawCommand());
        return new Prompt(promptText);
    }


    @Override
    public void saveTodoFromAIResponse(AIChatRequest aiChatRequest, String response, Jwt jwt) {
        try {
            CreateTodoDTO createTodoDTO = CreateTodoDTO.builder()
                    .title(response)
                    .state(State.valueOf(aiChatRequest.getTag()))
                    .createdAt(LocalDateTime.now())
                    .build();

            createAndUpdateTodoService.createTodo(createTodoDTO, aiChatRequest.getProjectId(), jwt);

        } catch (Exception e) {
            log.error("할 일 저장 중 오류 발생", e);
            throw new CustomException(ErrorType.TODO_SAVE_FAILED);
        }
    }
}
