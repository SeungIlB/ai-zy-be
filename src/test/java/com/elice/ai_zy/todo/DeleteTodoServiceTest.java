package com.elice.ai_zy.todo;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.global.service.EntityFinderService;
import com.elice.ai_zy.global.tag.GlobalTag;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.todo.dto.CreateTodoDTO;
import com.elice.ai_zy.todo.dto.State;
import com.elice.ai_zy.todo.entity.Todo;
import com.elice.ai_zy.todo.repository.TodoRepository;
import com.elice.ai_zy.todo.service.impl.DeleteAndRestoreTodoServiceImpl;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DeleteTodoServiceTest extends BaseTodoServiceTest{
    @InjectMocks
    private DeleteAndRestoreTodoServiceImpl deleteAndRestoreTodoService;

    @Test
    void deleteTodoTest_Success() {
        // given
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(owner);
        when(entityFinderService.findProjectById(mockProject.getId())).thenReturn(mockProject);
        when(entityFinderService.findTodoById(todo.getId())).thenReturn(todo);
        when(todoRepository.save(any(Todo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        String deletedTodoId = deleteAndRestoreTodoService.deleteTodo(todo.getId(), mockProject.getId(), jwt);

        // then
        assertNotNull(deletedTodoId);
        assertEquals(todo.getId(), deletedTodoId);
        verify(todoRepository).save(argThat(savedTodo -> savedTodo.getDeletedAt() != null));
    }

    @Test
    void deleteTodoTest_ProjectNotFound() {
        // given
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(owner);
        when(entityFinderService.findProjectById(mockProject.getId())).thenThrow(new CustomException(ErrorType.PROJECT_NOT_FOUND));

        // when & then
        CustomException exception = assertThrows(CustomException.class, () ->
                deleteAndRestoreTodoService.deleteTodo(todo.getId(), mockProject.getId(), jwt));

        assertEquals(ErrorType.PROJECT_NOT_FOUND, exception.getErrorType());
        verify(entityFinderService).findProjectById(mockProject.getId());
    }

    @Test
    void deleteTodoTest_TodoNotFound() {
        // given
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(owner);
        when(entityFinderService.findProjectById(mockProject.getId())).thenReturn(mockProject);
        when(entityFinderService.findTodoById(todo.getId())).thenThrow(new CustomException(ErrorType.TODO_NOT_FOUND));

        // when & then
        CustomException exception = assertThrows(CustomException.class, () ->
                deleteAndRestoreTodoService.deleteTodo(todo.getId(), mockProject.getId(), jwt));

        assertEquals(ErrorType.TODO_NOT_FOUND, exception.getErrorType());
        verify(entityFinderService).findTodoById(todo.getId());
    }

    @Test
    void deleteTodoTest_UserNotFound() {
        // given
        when(entityFinderService.findUserByJwt(jwt)).thenThrow(new CustomException(ErrorType.USER_NOT_FOUND));

        // when & then
        CustomException exception = assertThrows(CustomException.class, () ->
                deleteAndRestoreTodoService.deleteTodo(todo.getId(), mockProject.getId(), jwt));

        assertEquals(ErrorType.USER_NOT_FOUND, exception.getErrorType());
        verify(entityFinderService).findUserByJwt(jwt);
    }
}
