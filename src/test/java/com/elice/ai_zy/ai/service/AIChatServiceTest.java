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
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;

import javax.validation.constraints.Null;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import static com.elice.ai_zy.ai.entity.AIChat.Action.SUMMARY_PROCEEDINGS;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


/*
확인하는 것(성공 시)
0. 유효한 데이터로 getAIChat 호출 시 Mock 객체가 올바르게 호출
1. getAIChat()이 aiChatCommandFactory.getCommand(mode)를 올바르게 호출하는지
2. command.execute(aiChatRequest, jwt)를 한 번만 실행하는지
3. saveAIChat(aiChatRequest, mode, result)을 올바르게 호출하는지
4. 최종적으로 AIChatResponse를 예상한 값으로 반환하는지
 */
/*
실패
1. 유효하지 않은 action
2. command가 null일 때
3. saveAIChat 실패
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

    @BeforeEach
    void setUp() {
        aiChatRequest = AIChatRequest.builder()
                .action("SUMMARY_PROCEEDINGS")
                .projectId("projectId")
                .tag("proceedingsId")
                .rawCommand("회의록 요약")
                .build();
        jwt = Mockito.mock(Jwt.class);
    }

    @DisplayName("유효한 데이터로 getAIChat 호출 시 Mock 객체가 올바르게 호출됨")
    @Test
    void givenValidRequest_whenGetAIChat_thenMocksAreCalledCorrectly() {
        // given
        AIChat.Action action = AIChat.Action.valueOf(aiChatRequest.getAction().toUpperCase());
        String result = "Some result";

        when(aiChatCommandFactory.getCommand(action)).thenReturn(aiChatCommand);
        when(aiChatCommand.execute(aiChatRequest, jwt)).thenReturn(CompletableFuture.completedFuture(result));

        AIChat savedAIChat = mock(AIChat.class);
        when(savedAIChat.getResponse()).thenReturn(result);

        when(aiChatRepository.save(any(AIChat.class))).thenReturn(savedAIChat); // save 메서드가 호출되면 savedAIChat 반환

        // Act
        aiChatServiceImpl.getAIChat(aiChatRequest, jwt).join();

        // Verify 호출 순서
        InOrder inOrder = Mockito.inOrder(aiChatCommandFactory, aiChatCommand, aiChatRepository);

        inOrder.verify(aiChatCommandFactory).getCommand(Mockito.any());
        inOrder.verify(aiChatCommand).execute(Mockito.eq(aiChatRequest), Mockito.eq(jwt));
        inOrder.verify(aiChatRepository).save(Mockito.any(AIChat.class));

        // 전달된 값 검증
        ArgumentCaptor<AIChatRequest> aiChatRequestCaptor = ArgumentCaptor.forClass(AIChatRequest.class);
        ArgumentCaptor<AIChat> aiChatCaptor = ArgumentCaptor.forClass(AIChat.class);

        Mockito.verify(aiChatCommand).execute(aiChatRequestCaptor.capture(), Mockito.eq(jwt));
        Mockito.verify(aiChatRepository).save(aiChatCaptor.capture());
        assertEquals(aiChatRequest, aiChatRequestCaptor.getValue());

        // 요청 객체 검증
        AIChatRequest capturedRequest = aiChatRequestCaptor.getValue();
        assertEquals("회의록 요약", capturedRequest.getRawCommand());

        // 저장된 데이터 검증
        AIChat capturedAIChat = aiChatCaptor.getValue();
        assertEquals(SUMMARY_PROCEEDINGS, capturedAIChat.getAction());
    }



    @DisplayName("유효한 action으로 getAIChat을 호출하면 정상적인 응답을 반환")
    @Test
    void givenValidMode_whenGetAIChat_thenReturnValidResponse() {
        // given
        AIChat.Action action = SUMMARY_PROCEEDINGS;
        String result = "Some result";

        when(aiChatCommandFactory.getCommand(action)).thenReturn(aiChatCommand);
        when(aiChatCommand.execute(aiChatRequest, jwt)).thenReturn(CompletableFuture.completedFuture(result));

        AIChat savedAIChat = mock(AIChat.class);
        when(savedAIChat.getResponse()).thenReturn(result);

        when(aiChatRepository.save(any(AIChat.class))).thenReturn(savedAIChat); // save 메서드가 호출되면 savedAIChat 반환

        // when
        AIChatResponse response = aiChatServiceImpl.getAIChat(aiChatRequest, jwt).join();

        // then
        assertNotNull(response);
        assertEquals(result, response.getResponse());
        verify(aiChatCommandFactory, times(1)).getCommand(action);
        verify(aiChatCommand, times(1)).execute(aiChatRequest, jwt);
        verify(aiChatRepository, times(1)).save(any(AIChat.class));

    }

    @DisplayName("유효하지 않은 action이 들어오면 AI_CHAT_INVALID_ACTION 발생")
    @Test
    void givenInvalidMode_whenGetAIChat_thenThrowCustomException() {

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

    @DisplayName("command가 null일 때 AI_CHAT_INVALID_ACTION 발생")
    @Test
    void givenNullCommand_whenGetAIChat_thenThrowNPE() {
        // Given
        AIChatRequest aiChatRequest = AIChatRequest.builder()
                .action("SUMMARY_PROCEEDINGS")
                .projectId("projectId")
                .tag("proceedingsId")
                .rawCommand("회의록 요약")
                .build();

        AIChat.Action action = AIChat.Action.valueOf(aiChatRequest.getAction().toUpperCase());

        when(aiChatCommandFactory.getCommand(action)).thenReturn(null);

        // When & Then
        CustomException exception = assertThrows(CustomException.class, () -> {
            aiChatServiceImpl.getAIChat(aiChatRequest, jwt);
        });

        // 예외 메시지가 null이 아님을 확인
        assertNotNull(exception.getMessage());

        verify(aiChatCommandFactory, times(1)).getCommand(action);
        verify(aiChatCommand, never()).execute(any(), any());
        verify(aiChatRepository, never()).save(any());
    }

    @DisplayName("saveAIChat 실패 시 DataAccessException 발생")
    @Test
    void whenSaveAIChatFails_thenThrowException() {
        // Given
        AIChatRequest aiChatRequest = AIChatRequest.builder()
                .action("SUMMARY_PROCEEDINGS")
                .projectId("projectId")
                .tag("proceedingsId")
                .rawCommand("회의록 요약")
                .build();

        AIChat.Action action = SUMMARY_PROCEEDINGS;

        AIChatCommand mockCommand = mock(AIChatCommand.class);
        when(aiChatCommandFactory.getCommand(action)).thenReturn(mockCommand);
        when(mockCommand.execute(any(), any())).thenReturn(CompletableFuture.completedFuture("AI 처리 결과"));


        // saveAIChat이 호출될 때 예외 발생하도록 설정
        when(aiChatRepository.save(any())).thenThrow(new DataAccessException("DB 저장 실패") {});

        // When & Then
        CompletableFuture<AIChatResponse> future = aiChatServiceImpl.getAIChat(aiChatRequest, jwt);

        // CompletionException 발생하고 내부 예외 확인
        CompletionException exception = assertThrows(CompletionException.class, () -> {
            future.join(); // 비동기 작업이 끝날 때까지 기다린 후 예외가 발생하는지 검증
        });

        // 예외 메시지 검증: CompletionException의 원인인 DataAccessException 검증
        Throwable cause = exception.getCause();
        assertTrue(cause instanceof DataAccessException);
        assertEquals("DB 저장 실패", cause.getMessage());


//        // saveAIChat이 호출될 때 예외 발생하도록 설정
//        when(aiChatRepository.save(any())).thenThrow(new DataAccessException("DB 저장 실패") {});

//        // When & Then
//        DataAccessException exception = assertThrows(DataAccessException.class, () -> {
//            aiChatServiceImpl.getAIChat(aiChatRequest, jwt);
//        });

        // 실행 검증
        verify(aiChatCommandFactory, times(1)).getCommand(action);
        verify(mockCommand, times(1)).execute(any(), any());
        verify(aiChatRepository, times(1)).save(any()); // save가 한 번 호출되었는지 확인
    }
}