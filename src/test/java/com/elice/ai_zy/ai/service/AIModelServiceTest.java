package com.elice.ai_zy.ai.service;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.service.impl.AIModelServiceImpl;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.service.ReadProceedingsService;
import com.elice.ai_zy.todo.service.CreateAndUpdateTodoService;
import org.hibernate.result.Output;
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

import javax.xml.transform.Result;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AIModelServiceTest {

    @Mock
    private OpenAiChatModel openAiChatModel;

    @Mock
    private ReadProceedingsService readProceedingsService;

    @Mock
    private CreateAndUpdateTodoService createAndUpdateTodoService;

    @Mock
    private Jwt jwt;

    @InjectMocks
    AIModelServiceImpl aiModelServiceImpl;

    private AIChatRequest aiChatRequest;

    @BeforeEach
    void setUp() {

        jwt = mock(Jwt.class);
    }


    @DisplayName("정상적으로 회의록을 요약하는 경우")
    @Test
    void givenValidProceedings_whenGenerateSummaryFromProceedings_thenReturnsSummary() {

        // given
        aiChatRequest = AIChatRequest.builder()
                .action("SUMMARY_PROCEEDINGS")
                .projectId("projectId")
                .tag("proceedingsId")
                .rawCommand("회의록 요약")
                .build();

        Proceedings mockProceedings = mock(Proceedings.class);
        when(readProceedingsService.readProceedingById(aiChatRequest.getProjectId(), aiChatRequest.getTag(), jwt))
                .thenReturn(mockProceedings);

        String expectedSummaryResponse = "요약된 회의 내용";
        ChatResponse mockChatResponse = mock(ChatResponse.class);
        Generation mockGeneration = mock(Generation.class);
        AssistantMessage mockMessage = mock(AssistantMessage.class);

        when(openAiChatModel.call(any(Prompt.class))).thenReturn(mockChatResponse);
        when(mockChatResponse.getResult()).thenReturn(mockGeneration);
        when(mockGeneration.getOutput()).thenReturn(mockMessage);
        when(mockMessage.getText()).thenReturn(expectedSummaryResponse);

        // when
        String summary = aiModelServiceImpl.generateSummaryFromProceedings(aiChatRequest, jwt);

        // then
        assertEquals(expectedSummaryResponse, summary);
        verify(readProceedingsService, times(1)).readProceedingById("projectId", "proceedingsId", jwt);
        verify(openAiChatModel, times(1)).call(any(Prompt.class));

    }

    @DisplayName("정상적으로 할 일을 생성하는 경우")
    @Test
    void givenValidTodoRequest_whenGenerateTodo_thenSavesTodo() {

        // given
        aiChatRequest = AIChatRequest.builder()
                .action("CREATE_TODO")
                .projectId("projectId")
                .tag("긴급")
                .rawCommand("디자인 회의")
                .build();

        String expectedSummaryResponse = aiChatRequest.getRawCommand();
        ChatResponse mockChatResponse = mock(ChatResponse.class);
        Generation mockGeneration = mock(Generation.class);
        AssistantMessage mockMessage = mock(AssistantMessage.class);

        when(openAiChatModel.call(any(Prompt.class))).thenReturn(mockChatResponse);
        when(mockChatResponse.getResult()).thenReturn(mockGeneration);
        when(mockGeneration.getOutput()).thenReturn(mockMessage);
        when(mockMessage.getText()).thenReturn(expectedSummaryResponse);

        // when
        String result = aiModelServiceImpl.generateTodo(aiChatRequest, jwt);

        // then
        assertEquals("추가되었습니다.", result);
        verify(openAiChatModel, times(1)).call(any(Prompt.class));

    }
}
