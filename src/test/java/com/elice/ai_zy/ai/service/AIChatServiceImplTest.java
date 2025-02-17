package com.elice.ai_zy.ai.service;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.dto.AIChatResponse;
import com.elice.ai_zy.ai.entity.AIChat;
import com.elice.ai_zy.ai.repository.AIChatRepository;
import com.elice.ai_zy.ai.service.impl.AIChatServiceImpl;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.service.ProceedingsService;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.entity.ProjectTag;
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

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AIChatServiceImplTest {

    @Mock
    private ProceedingsService proceedingsService;

    @Mock
    private OpenAiChatModel openAIChatModel;

    @Mock
    private AIChatRepository aiChatRepository;

    @InjectMocks
    private AIChatServiceImpl aiChatServiceImpl;  // 테스트할 실제 객체


    @DisplayName("AI 회의록 요약 테스트")
    @Test
    void getAIChat_ShouldReturnSummaryResponse() {

        // Given

        //mock project setting
        Project mockProject = new Project();
        mockProject.setId(UUID.randomUUID().toString());
        mockProject.setTitle("프로젝트 제목");
        mockProject.setDescription("프로젝트 설명");
        mockProject.setTag(ProjectTag.개발);

        //mock proceeding setting
        Proceedings mockProceedings = Proceedings.builder()
                .project(mockProject)
                .proceedingsId(UUID.randomUUID().toString())
                .contents(
                        "2024년 2월 14일 오후 2시부터 3시 30분까지 온라인(Zoom)에서 개발팀 회의가 진행되었다. " +
                                "참석자는 백엔드 개발을 담당하는 김민수, 프론트엔드 개발 담당 이지연, DevOps 담당 박정훈, 프로젝트 매니저(PM) 최윤아, 그리고 QA 담당 정우성이었다.")
                .build();

        AIChatRequest request = AIChatRequest.builder()
                .projectId(mockProject.getId())
                .proceedingsId(mockProceedings.getProceedingsId())
                .mode(AIChat.Mode.SUMMARY.toString())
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

        when(proceedingsService.readProceedingById(mockProject.getId(), mockProceedings.getProceedingsId())).thenReturn(mockProceedings);


        // When
        AIChatResponse response = aiChatServiceImpl.getAIChat(request);

        // Then
        assertNotNull(response);
        assertEquals("요약된 회의 내용", response.getResponse());

        //mock 메서드가 호출되었는지 검증
        verify(proceedingsService).readProceedingById(mockProject.getId(), mockProceedings.getProceedingsId());
        verify(aiChatRepository, times(1)).save(ArgumentMatchers.any(AIChat.class));
    }
}


