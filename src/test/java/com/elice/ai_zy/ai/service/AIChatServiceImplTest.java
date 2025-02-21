package com.elice.ai_zy.ai.service;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.dto.AIChatResponse;
import com.elice.ai_zy.ai.entity.AIChat;
import com.elice.ai_zy.ai.repository.AIChatRepository;
import com.elice.ai_zy.ai.service.impl.AIChatServiceImpl;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.service.ProceedingsService;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.entity.ProjectTag;
import org.junit.jupiter.api.BeforeEach;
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
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static com.elice.ai_zy.proceedings.dto.ProceedingsTags.일반;
import static com.elice.ai_zy.projects.entity.ProjectTag.개발;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AIChatServiceImplTest {

//    @Mock
//    private ProceedingsService proceedingsService;
//    @Mock
//    private OpenAiChatModel openAIChatModel;
//    @Mock
//    private AIChatRepository aiChatRepository;
//    @InjectMocks
//    private AIChatServiceImpl aiChatServiceImpl;  // 테스트할 실제 객체
//
//    private Jwt jwt;
//
//    @BeforeEach
//    void setUp() {
//        jwt = mock(Jwt.class);
//    }
//
//
//    @DisplayName("AI 회의록 요약 테스트")
//    @Test
//    void getAIChat_ShouldReturnSummaryResponse() {
//
//        // Given
//
//        //Project Mock setting
//        String projectId = UUID.randomUUID().toString();
//        String proceedingsId = UUID.randomUUID().toString();
//
//        Project mockProject = new Project();
//        mockProject.setId(projectId);
//        mockProject.setTitle("프로젝트 제목");
//        mockProject.setDescription("프로젝트 설명");
//        mockProject.setTag(ProjectTag.개발);
//
//        //Proccedings Mock setting
//        Proceedings mockProceedings = Proceedings.builder()
//                .project(mockProject)
//                .proceedingsId(proceedingsId)
//                .contents(
//                        "2024년 2월 14일 오후 2시부터 3시 30분까지 온라인(Zoom)에서 개발팀 회의가 진행되었다. " +
//                                "참석자는 백엔드 개발을 담당하는 김민수, 프론트엔드 개발 담당 이지연, DevOps 담당 박정훈, 프로젝트 매니저(PM) 최윤아, 그리고 QA 담당 정우성이었다.")
//                .build();
//
//        AIChatRequest request = AIChatRequest.builder()
//                .projectId(projectId)
//                .info(proceedingsId)
//                .mode(AIChat.Mode.SUMMARY.toString())
//                .build();
//
//        //AI 응답 관련 Mock setting
//        String expectedSummaryResponse = "요약된 회의 내용";
//        Prompt mockPrompt = new Prompt("다음 회의록 내용을 요약해줘. \n\n" + mockProceedings.getContents());
//        ChatResponse mockChatResponse = mock(ChatResponse.class);
//        Generation mockResult = mock(Generation.class);
//        AssistantMessage mockMessage = mock(AssistantMessage.class);
//
//
//        //AI 응답 관련 Mock 동작 setting
//        when(openAIChatModel.call(mockPrompt)).thenReturn(mockChatResponse);
//        when(mockChatResponse.getResult()).thenReturn(mockResult);
//        when(mockResult.getOutput()).thenReturn(mockMessage);
//        when(mockMessage.getText()).thenReturn(expectedSummaryResponse);
//
//
//        //서비스 & DB 관련 Mock setting
//        when(proceedingsService.readProceedingById(mockProject.getId(), mockProceedings.getProceedingsId()))
//                .thenReturn(mockProceedings);
//
//        AIChat mockAIChat = AIChat.builder()
//                .mode(AIChat.Mode.SUMMARY)
//                .rawCommand(request.getRawCommand())
//                .response(expectedSummaryResponse)
//                .build();
//
//        when(aiChatRepository.save(any(AIChat.class))).thenReturn(mockAIChat);
//
//
//        // When
//        AIChatResponse response = aiChatServiceImpl.getAIChat(request, jwt);
//
//        // Then
//        assertNotNull(response);
//        assertEquals(expectedSummaryResponse, response.getResponse());
//
//        //mock 메서드가 호출되었는지 검증
//        verify(proceedingsService).readProceedingById(mockProject.getId(), mockProceedings.getProceedingsId());
//        verify(aiChatRepository, times(1)).save(ArgumentMatchers.any(AIChat.class));
//    }
}


