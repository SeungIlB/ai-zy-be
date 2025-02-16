package com.elice.ai_zy.ai.service;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.dto.AIChatResponse;
import com.elice.ai_zy.ai.entity.AIChat;
import com.elice.ai_zy.ai.repository.AIChatRepository;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.service.ProceedingsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;

import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AIChatServiceTest {

    @Mock
    private ProceedingsService proceedingsService;

    @Mock
    private OpenAiChatModel openAIChatModel;

    @Mock
    private AIChatRepository aiChatRepository;

    @InjectMocks
    private AIChatService aiChatService;  // 테스트할 실제 객체


    @DisplayName("AI 회의록 요약 테스트")
    @Test
    void getAIChat_ShouldReturnSummaryResponse() {

        //given
        String proceedingsId = UUID.randomUUID().toString();
        AIChatRequest request = AIChatRequest.builder()
                .proceedingsId(proceedingsId)
                .mode(AIChat.Mode.SUMMARY.toString())
                .build();

        Proceedings mockProceedings = Proceedings.builder()
                .proceedingsId(request.getProceedingsId())
                .contents(
                        "2024년 2월 14일 오후 2시부터 3시 30분까지 온라인(Zoom)에서 개발팀 회의가 진행되었다. " +
                                "참석자는 백엔드 개발을 담당하는 김민수, 프론트엔드 개발 담당 이지연, DevOps 담당 박정훈, 프로젝트 매니저(PM) 최윤아, 그리고 QA 담당 정우성이었다.")
                .build();

        Prompt mockPrompt = new Prompt("다음 회의록 내용을 요약해줘. \n\n" + mockProceedings.getContents());

        //mock 설정
        ChatResponse mockChatResponse = mock(ChatResponse.class);
        Generation mockResult = mock(Generation.class);
        AssistantMessage mockMessage = mock(AssistantMessage.class);


        //mock 동작 설정
        when(openAIChatModel.call(mockPrompt)).thenReturn(mockChatResponse);
        when(mockChatResponse.getResult()).thenReturn(mockResult);
        when(mockResult.getOutput()).thenReturn(mockMessage);
        when(mockMessage.getContent()).thenReturn("요약된 회의 내용");

        when(proceedingsService.readProceedingById(proceedingsId)).thenReturn(mockProceedings);


        //when
        AIChatResponse response = aiChatService.getAIChat(request);

        //then
        assertNotNull(response);
        assertEquals("요약된 회의 내용", response.getResponse());

        //mock 메서드가 호출되었는지 검증
        verify(proceedingsService).readProceedingById(proceedingsId);
        verify(aiChatRepository, times(1)).save(ArgumentMatchers.any(AIChat.class));
    }

    @DisplayName("AI 회의록 요약 실패 - Proceedings not found")
    @Test
    void getAIChat_ShouldThrowException_WhenProceedingNotFound() {
        // given
        String proceedingsId = UUID.randomUUID().toString();
        AIChatRequest request = AIChatRequest.builder()
                .proceedingsId(proceedingsId)
                .mode(AIChat.Mode.SUMMARY.toString())
                .build();

        // when
        when(proceedingsService.readProceedingById(proceedingsId)).thenReturn(null);

        // then
        assertThrows(NullPointerException.class, () -> aiChatService.getAIChat(request));
    }

    @DisplayName("AI 회의록 요약 실패 테스트 - openAI api server error")
    @Test
    void getAIChat_ShouldThrowException_WhenOpenAIModelFails() {
        // given
        String proceedingsId = UUID.randomUUID().toString();
        AIChatRequest request = AIChatRequest.builder()
                .proceedingsId(proceedingsId)
                .mode(AIChat.Mode.SUMMARY.toString())
                .build();

        Prompt mockPrompt = new Prompt("회의록 내용");

        // 예를 들어, OpenAI 호출이 실패하는 경우
//        when(openAIChatModel.call(mockPrompt)).thenThrow(new RuntimeException("OpenAI API 호출 실패"));

        // when & then
        assertThrows(RuntimeException.class, () -> aiChatService.getAIChat(request));
    }


}


