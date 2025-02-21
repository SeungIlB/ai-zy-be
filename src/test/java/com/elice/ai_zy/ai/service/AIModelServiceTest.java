package com.elice.ai_zy.ai.service;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.service.impl.AIModelServicImpl;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.service.ProceedingsService;
import com.elice.ai_zy.todo.service.TodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AIModelServiceTest {

    @Mock
    private OpenAiChatModel openAiChatModel;

    @Mock
    private ProceedingsService proceeduresService;

    @Mock
    private TodoService todoService;

    @Mock
    private AIChatRequest aiChatRequest;

    @Mock
    private Jwt jwt;

    @InjectMocks
    AIModelServicImpl aiModelServiceImpl;

    @Test
    void testGenerateSummaryFromProceedings() {
        // given
//        String projectId = "projectId";
//        String tags = "tag";
//        String contents = "회의록 내용";
//        Proceedings proceedings = Proceedings.builder()
//                        .proceedingsId(projectId)
//                                .title()
//
//        when(aiChatRequest.getProjectId()).thenReturn(projectId);
//        when(aiChatRequest.getTag()).thenReturn(tag);
//        when(proceeduresService.readProceedingById(projectId, tag)).thenReturn(proceedings);
//
//        Prompt prompt = mock(Prompt.class);
//        when(openAiChatModel.call(any(Prompt.class))).thenReturn(mock(ChatResponse.class));
//        when(openAiChatModel.call(any(Prompt.class)).getResult().getOutput().getText()).thenReturn("회의록 요약");
//
//        // when
//        String result = aiModelServiceImpl.generateSummaryFromProceedings(aiChatRequest);
//
//        // then
//        assertNotNull(result);
//        assertEquals("회의록 요약", result);
//        verify(proceeduresService, times(1)).readProceedingById(projectId, tag);
//        verify(openAiChatModel, times(1)).call(any(Prompt.class));
    }



}
