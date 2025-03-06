package com.elice.ai_zy.ai.service;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.service.impl.AISummaryProceedingsServiceImpl;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.service.ReadProceedingsService;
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
public class AISummaryProceedingsServiceTest {

    @Mock
    private OpenAiChatModel openAiChatModel;

    @Mock
    private ReadProceedingsService readProceedingsService;

    @Mock
    private CreateAndUpdateTodoService createAndUpdateTodoService;

    @Mock
    private Jwt jwt;

    @InjectMocks
    AISummaryProceedingsServiceImpl aiSummaryProceedingsService;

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
        String summary = aiSummaryProceedingsService.generateSummaryFromProceedings(aiChatRequest, jwt).join();

        // then
        assertEquals(expectedSummaryResponse, summary);
        verify(readProceedingsService, times(1)).readProceedingById("projectId", "proceedingsId", jwt);
        verify(openAiChatModel, times(1)).call(any(Prompt.class));

    }
}
