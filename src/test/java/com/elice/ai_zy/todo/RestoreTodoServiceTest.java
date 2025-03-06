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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RestoreTodoServiceTest extends BaseTodoServiceTest{
    @InjectMocks
    private DeleteAndRestoreTodoServiceImpl restoreTodoService;

    @Test
    void restoreTodoTest_Success() {
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(owner);
        when(entityFinderService.findProjectById(mockProject.getId())).thenReturn(mockProject);
        when(entityFinderService.findTodoById(todo.getId())).thenReturn(todo);
        doNothing().when(entityFinderService).validateTodoRestoration(todo);
        when(todoRepository.save(any(Todo.class))).thenReturn(todo);

        Todo restoredTodo = restoreTodoService.restoreTodo(todo.getId(), mockProject.getId(), jwt);

        assertNotNull(restoredTodo);
        assertNull(restoredTodo.getDeletedAt());
        verify(todoRepository, times(1)).save(any(Todo.class));
    }

    @Test
    void restoreTodoTest_UserNotFound() {
        when(entityFinderService.findUserByJwt(jwt)).thenThrow(new CustomException(ErrorType.UNAUTHORIZED));

        CustomException exception = assertThrows(CustomException.class,
                () -> restoreTodoService.restoreTodo(todo.getId(), mockProject.getId(), jwt)
        );
        assertEquals(ErrorType.UNAUTHORIZED, exception.getErrorType());
    }

    @Test
    void restoreTodoTest_ProjectNotFound() {
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(owner);
        when(entityFinderService.findProjectById(mockProject.getId()))
                .thenThrow(new CustomException(ErrorType.PROJECT_NOT_FOUND));

        CustomException exception = assertThrows(CustomException.class,
                () -> restoreTodoService.restoreTodo(todo.getId(), mockProject.getId(), jwt)
        );
        assertEquals(ErrorType.PROJECT_NOT_FOUND, exception.getErrorType());
    }

    @Test
    void restoreTodoTest_TodoNotFound() {
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(owner);
        when(entityFinderService.findProjectById(mockProject.getId())).thenReturn(mockProject);
        when(entityFinderService.findTodoById(todo.getId()))
                .thenThrow(new CustomException(ErrorType.TODO_NOT_FOUND));

        CustomException exception = assertThrows(CustomException.class,
                () -> restoreTodoService.restoreTodo(todo.getId(), mockProject.getId(), jwt)
        );
        assertEquals(ErrorType.TODO_NOT_FOUND, exception.getErrorType());
    }
}
