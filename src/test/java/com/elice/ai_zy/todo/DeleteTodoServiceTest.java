package com.elice.ai_zy.todo;

import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.todo.entity.Todo;
import com.elice.ai_zy.todo.service.impl.DeleteAndRestoreTodoServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DeleteTodoServiceTest extends BaseTodoServiceTest{
    @InjectMocks
    private DeleteAndRestoreTodoServiceImpl deleteAndRestoreTodoService;

    @Test
    void deleteTodoTest_Success() {
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(owner);
        when(entityFinderService.findProjectById(mockProject.getId())).thenReturn(mockProject);
        when(entityFinderService.findTodoById(todo.getId())).thenReturn(todo);
        when(todoRepository.save(any(Todo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String deletedTodoId = deleteAndRestoreTodoService.deleteTodo(todo.getId(), mockProject.getId(), jwt);

        assertNotNull(deletedTodoId);
        assertEquals(todo.getId(), deletedTodoId);
        verify(todoRepository).save(argThat(savedTodo -> savedTodo.getDeletedAt() != null));
    }

    @Test
    void deleteTodoTest_ProjectNotFound() {
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(owner);
        when(entityFinderService.findProjectById(mockProject.getId())).thenThrow(new CustomException(ErrorType.PROJECT_NOT_FOUND));

        CustomException exception = assertThrows(CustomException.class, () ->
                deleteAndRestoreTodoService.deleteTodo(todo.getId(), mockProject.getId(), jwt));

        assertEquals(ErrorType.PROJECT_NOT_FOUND, exception.getErrorType());
        verify(entityFinderService).findProjectById(mockProject.getId());
    }

    @Test
    void deleteTodoTest_TodoNotFound() {
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(owner);
        when(entityFinderService.findProjectById(mockProject.getId())).thenReturn(mockProject);
        when(entityFinderService.findTodoById(todo.getId())).thenThrow(new CustomException(ErrorType.TODO_NOT_FOUND));

        CustomException exception = assertThrows(CustomException.class, () ->
                deleteAndRestoreTodoService.deleteTodo(todo.getId(), mockProject.getId(), jwt));

        assertEquals(ErrorType.TODO_NOT_FOUND, exception.getErrorType());
        verify(entityFinderService).findTodoById(todo.getId());
    }

    @Test
    void deleteTodoTest_UserNotFound() {
        when(entityFinderService.findUserByJwt(jwt)).thenThrow(new CustomException(ErrorType.USER_NOT_FOUND));

        CustomException exception = assertThrows(CustomException.class, () ->
                deleteAndRestoreTodoService.deleteTodo(todo.getId(), mockProject.getId(), jwt));

        assertEquals(ErrorType.USER_NOT_FOUND, exception.getErrorType());
        verify(entityFinderService).findUserByJwt(jwt);
    }
}
