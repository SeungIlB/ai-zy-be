package com.elice.ai_zy.ai.service;

import com.elice.ai_zy.ai.command.AIChatCommand;
import com.elice.ai_zy.ai.command.AIChatCommandFactory;
import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.dto.AIChatResponse;
import com.elice.ai_zy.ai.entity.AIChat;
import com.elice.ai_zy.ai.repository.AIChatRepository;
import com.elice.ai_zy.ai.service.impl.AIChatServiceImpl;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import org.apache.commons.lang3.builder.DiffExclude;
import org.checkerframework.checker.units.qual.A;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


/*
확인하는 것
1. getAIChat()이 aiChatCommandFactory.getCommand(mode)를 올바르게 호출하는지
2. command.execute(aiChatRequest, jwt)를 한 번만 실행하는지
3. saveAIChat(aiChatRequest, mode, result)을 올바르게 호출하는지
4. 최종적으로 AIChatResponse를 예상한 값으로 반환하는지
 */

@ExtendWith(MockitoExtension.class)
public class AIChatServiceTest {

    @Mock
    private AIChatCommandFactory aiChatCommandFactory;

    @Mock
    private AIChatRepository aiChatRepository;

    @Mock
    private AIChatCommand aiChatCommand;

    @Mock
    private Jwt jwt;

    //실제 검사할 객체
    @InjectMocks
    private AIChatServiceImpl aiChatServiceImpl;

    private AIChatRequest aiChatRequest;


    @DisplayName("유효한 action으로 getAIChat을 호출하면 정상적인 응답을 반환")
    @Test
    void givenValidMode_whenGetAIChat_thenReturnValidResponse() {
        // given
        aiChatRequest = AIChatRequest.builder()
                .action("SUMMARY_PROCEEDINGS")
                .projectId("projectId")
                .tag("proceedingsId")
                .rawCommand("회의록 요약")
                .build();

        AIChat.Action action = AIChat.Action.SUMMARY_PROCEEDINGS;
        String result = "Some result";

        when(aiChatCommandFactory.getCommand(action)).thenReturn(aiChatCommand);
        when(aiChatCommand.execute(aiChatRequest, jwt)).thenReturn(result);

        AIChat savedAIChat = mock(AIChat.class);
        when(savedAIChat.getResponse()).thenReturn(result);

        when(aiChatRepository.save(any(AIChat.class))).thenReturn(savedAIChat); // save 메서드가 호출되면 savedAIChat 반환

        // when
        AIChatResponse response = aiChatServiceImpl.getAIChat(aiChatRequest, jwt);

        // then
        assertNotNull(response);
        assertEquals(result, response.getResponse());
        verify(aiChatCommandFactory, times(1)).getCommand(action);
        verify(aiChatCommand, times(1)).execute(aiChatRequest, jwt);
        verify(aiChatRepository, times(1)).save(any(AIChat.class));

    }

    @DisplayName("유효하지 않은 action이 들어오면 CustomException 발생")
    @Test
    void testGetAIChat_invalidAction() {

        // given
        aiChatRequest = AIChatRequest.builder()
                .action("INVALID_ACTION")
                .projectId("projectId")
                .tag("proceedingsId")
                .rawCommand("회의록 요약")
                .build();

        // When & Then
        CustomException exception = assertThrows(CustomException.class, () -> {
            aiChatServiceImpl.getAIChat(aiChatRequest, jwt);
        });

        assertEquals(ErrorType.AI_CHAT_INVALID_ACTION, exception.getErrorType());
        verify(aiChatCommandFactory, never()).getCommand(any());
        verify(aiChatCommand, never()).execute(any(), any());
        verify(aiChatRepository, never()).save(any());

    }

    @Test
    @DisplayName("command가 null일 때 CustomException 발생")
    void testGetAIChat_commandNotFound() {
        // Given
//        AIChatRequest aiChatRequest = AIChatRequest.builder()
//                .action("SUMMARY_PROCEEDINGS")
//                .projectId("projectId")
//                .tag("proceedingsId")
//                .rawCommand("회의록 요약")
//                .build();
//
//        AIChat.Action action = AIChat.Action.valueOf(aiChatRequest.getAction().toUpperCase());
//
//        when(aiChatCommandFactory.getCommand(action)).thenReturn(null);
//
//        // When & Then
//        CustomException exception = assertThrows(CustomException.class, () -> {
//            aiChatServiceImpl.getAIChat(aiChatRequest, jwt);
//        });
//
//        assertEquals(ErrorType.AI_CHAT_INVALID_ACTION, exception.getErrorType());
//        verify(aiChatCommandFactory, times(1)).getCommand(action);
//        verify(aiChatCommand, never()).execute(any(), any());
//        verify(aiChatRepository, never()).save(any());
    }
}