package com.elice.ai_zy.ai.service;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.service.impl.AICreateTodoServiceImpl;
import com.elice.ai_zy.todo.service.CreateAndUpdateTodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;


@ExtendWith(MockitoExtension.class)
public class AICreateTodoServiceTest {

    @Mock
    private OpenAiChatModel openAiChatModel;

    @Mock
    private CreateAndUpdateTodoService createAndUpdateTodoService;

    @Mock
    private Jwt jwt;

    @InjectMocks
    AICreateTodoServiceImpl aiCreateTodoService;

    private AIChatRequest aiChatRequest;

    @BeforeEach
    void setUp() {
        jwt = mock(Jwt.class);
    }


    @DisplayName("정상적으로 할 일을 생성하는 경우")
    @Test
    void givenValidTodoRequest_whenGenerateTodo_thenSavesTodo() {

        // given
        aiChatRequest = AIChatRequest.builder()
                .action("CREATE_TODO")
                .projectId("projectId")
                .tag("긴급")
                .rawCommand("오늘 저녁 7시 디자인 회의해야해")
                .build();

        String expectedSummaryResponse = "오늘 저녁 7시 디자인 회의";
        ChatResponse mockChatResponse = mock(ChatResponse.class);
        Generation mockGeneration = mock(Generation.class);
        AssistantMessage mockMessage = mock(AssistantMessage.class);

        when(openAiChatModel.call(any(Prompt.class))).thenReturn(mockChatResponse);
        when(mockChatResponse.getResult()).thenReturn(mockGeneration);
        when(mockGeneration.getOutput()).thenReturn(mockMessage);
        when(mockMessage.getText()).thenReturn(expectedSummaryResponse);

        // when
        String result = aiCreateTodoService.generateTodo(aiChatRequest, jwt).join();

        // then
        assertTrue(result.contains("추가되었습니다."));
        verify(openAiChatModel, times(1)).call(any(Prompt.class));

    }
}
