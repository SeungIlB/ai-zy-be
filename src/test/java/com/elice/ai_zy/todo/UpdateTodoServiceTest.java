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
public class UpdateTodoServiceTest extends BaseTodoServiceTest{
    @InjectMocks
    private CreateAndUpdateTodoServiceImpl createAndUpdateTodoService;

    @Mock
    private UpdateTodoDTO updateTodoDTO;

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
                .build();

        when(todoRepository.save(any(Todo.class))).thenReturn(updatedTodo);

        // When
        Todo result = createAndUpdateTodoService.updateTodo(todo.getId(), updateTodoDTO, mockProject.getId(), jwt);

        // Then
        assertNotNull(result);
        assertEquals(updateTodoDTO.getTitle(), result.getTitle());
        assertEquals(updateTodoDTO.getState(), result.getState());
        assertEquals(owner.getName(), result.getAssigneeName());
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
