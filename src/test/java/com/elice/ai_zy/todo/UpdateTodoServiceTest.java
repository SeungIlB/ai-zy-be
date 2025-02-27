package com.elice.ai_zy.todo;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.global.service.EntityFinderService;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.todo.dto.State;
import com.elice.ai_zy.todo.dto.UpdateTodoDTO;
import com.elice.ai_zy.todo.entity.Todo;
import com.elice.ai_zy.todo.repository.TodoRepository;
import com.elice.ai_zy.todo.service.impl.CreateAndUpdateTodoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UpdateTodoServiceTest {
    @InjectMocks
    private CreateAndUpdateTodoServiceImpl createAndUpdateTodoService;

    @Mock
    private TodoRepository todoRepository;

    @Mock
    private EntityFinderService entityFinderService;

    private Project mockProject;
    private User owner;
    private Jwt jwt;
    private Todo todo;
    private UpdateTodoDTO updateTodoDTO;

    @BeforeEach
    void setUp() {
        mockProject = new Project();
        mockProject.setId(UUID.randomUUID().toString());

        owner = new User();
        owner.setName("김민수");

        jwt = mock(Jwt.class);

        todo = Todo.builder()
                .id(UUID.randomUUID().toString())
                .title("기존 제목")
                .state(State.업무)
                .assigneeName(owner.getName())
                .project(mockProject)
                .createdAt(LocalDateTime.now())
                .build();

        updateTodoDTO = new UpdateTodoDTO();
        updateTodoDTO.setTitle("수정된 제목");
        updateTodoDTO.setState(State.업무);
    }

    @Test
    void updateTodoTest_Success() {
        // Given
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(owner);
        when(entityFinderService.findProjectById(mockProject.getId())).thenReturn(mockProject);
        when(entityFinderService.findTodoById(todo.getId())).thenReturn(todo);
        doNothing().when(entityFinderService).checkTodoBelongsToProject(todo, mockProject.getId());

        Todo updatedTodo = Todo.builder()
                .id(todo.getId())
                .title(updateTodoDTO.getTitle())
                .state(updateTodoDTO.getState())
                .assigneeName(owner.getName())
                .project(mockProject)
                .createdAt(todo.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        when(todoRepository.save(any(Todo.class))).thenReturn(updatedTodo);

        // When
        Todo result = createAndUpdateTodoService.updateTodo(todo.getId(), updateTodoDTO, mockProject.getId(), jwt);

        // Then
        assertNotNull(result);
        assertEquals(updateTodoDTO.getTitle(), result.getTitle()); // ✅ 제목이 변경되었는지 확인
        assertEquals(updateTodoDTO.getState(), result.getState()); // ✅ 상태가 변경되었는지 확인
        assertEquals(owner.getName(), result.getAssigneeName()); // ✅ 담당자가 동일한지 확인
        verify(todoRepository, times(1)).save(any(Todo.class));
    }


    @Test
    void updateTodoTest_UserNotFound() {
        // Given
        when(entityFinderService.findUserByJwt(jwt)).thenThrow(new CustomException(ErrorType.UNAUTHORIZED));

        // When & Then
        CustomException exception = assertThrows(CustomException.class,
                () -> createAndUpdateTodoService.updateTodo(todo.getId(), updateTodoDTO, mockProject.getId(), jwt)
        );
        assertEquals(ErrorType.UNAUTHORIZED, exception.getErrorType());
    }

    @Test
    void updateTodoTest_ProjectNotFound() {
        // Given
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(owner);
        when(entityFinderService.findProjectById(mockProject.getId()))
                .thenThrow(new CustomException(ErrorType.PROJECT_NOT_FOUND));

        // When & Then
        CustomException exception = assertThrows(CustomException.class,
                () -> createAndUpdateTodoService.updateTodo(todo.getId(), updateTodoDTO, mockProject.getId(), jwt)
        );
        assertEquals(ErrorType.PROJECT_NOT_FOUND, exception.getErrorType());
    }

    @Test
    void updateTodoTest_TodoNotFound() {
        // Given
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(owner);
        when(entityFinderService.findProjectById(mockProject.getId())).thenReturn(mockProject);
        when(entityFinderService.findTodoById(todo.getId()))
                .thenThrow(new CustomException(ErrorType.TODO_NOT_FOUND));

        // When & Then
        CustomException exception = assertThrows(CustomException.class,
                () -> createAndUpdateTodoService.updateTodo(todo.getId(), updateTodoDTO, mockProject.getId(), jwt)
        );
        assertEquals(ErrorType.TODO_NOT_FOUND, exception.getErrorType());
    }


}
