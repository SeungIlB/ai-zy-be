package com.elice.ai_zy.todo;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.global.service.EntityFinderService;
import com.elice.ai_zy.global.tag.GlobalTag;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.todo.dto.CreateTodoDTO;
import com.elice.ai_zy.todo.dto.State;
import com.elice.ai_zy.todo.dto.TodoResponseDTO;
import com.elice.ai_zy.todo.entity.Todo;
import com.elice.ai_zy.todo.repository.TodoRepository;
import com.elice.ai_zy.todo.service.impl.DeleteAndRestoreTodoServiceImpl;
import com.elice.ai_zy.todo.service.impl.ReadTodoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@TestPropertySource(properties = "pagination.proceedings.page-size=7")
public class ReadTodoServiceTest extends BaseTodoServiceTest{
    @InjectMocks
    private ReadTodoServiceImpl readTodoService;
    @BeforeEach
    void setUp() {
        // 페이지 크기 설정
        ReflectionTestUtils.setField(readTodoService, "pageSize", 7);
    }
    @Test
    void readTodoByIdTest_Success() {
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(mock(com.auth0.json.mgmt.users.User.class));
        when(entityFinderService.findProjectById(mockProject.getId())).thenReturn(mockProject);
        when(entityFinderService.findTodoById(todo.getId())).thenReturn(todo);
        doNothing().when(entityFinderService).checkTodoBelongsToProject(todo, mockProject.getId());

        Todo result = readTodoService.readTodoById(mockProject.getId(), todo.getId(), jwt);

        assertNotNull(result);
        assertEquals(todo.getId(), result.getId());
    }

    @Test
    void readTodoByIdTest_UserNotFound() {
        when(entityFinderService.findUserByJwt(jwt)).thenThrow(new CustomException(ErrorType.UNAUTHORIZED));

        CustomException exception = assertThrows(CustomException.class, () -> {
            readTodoService.readTodoById(mockProject.getId(), todo.getId(), jwt);
        });

        assertEquals(ErrorType.UNAUTHORIZED, exception.getErrorType());
    }

    @Test
    void readTodoByIdTest_ProjectNotFound() {
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(mock(com.auth0.json.mgmt.users.User.class));
        when(entityFinderService.findProjectById(mockProject.getId())).thenThrow(new CustomException(ErrorType.PROJECT_NOT_FOUND));

        CustomException exception = assertThrows(CustomException.class, () -> {
            readTodoService.readTodoById(mockProject.getId(), todo.getId(), jwt);
        });

        assertEquals(ErrorType.PROJECT_NOT_FOUND, exception.getErrorType());
    }

    @Test
    void readTodoByIdTest_TodoNotFound() {
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(mock(com.auth0.json.mgmt.users.User.class));
        when(entityFinderService.findProjectById(mockProject.getId())).thenReturn(mockProject);
        when(entityFinderService.findTodoById(todo.getId())).thenThrow(new CustomException(ErrorType.TODO_NOT_FOUND));

        CustomException exception = assertThrows(CustomException.class, () -> {
            readTodoService.readTodoById(mockProject.getId(), todo.getId(), jwt);
        });

        assertEquals(ErrorType.TODO_NOT_FOUND, exception.getErrorType());
    }

    @Test
    void readAllTodoTest_Success() {
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(mock(com.auth0.json.mgmt.users.User.class));
        when(entityFinderService.findProjectById(mockProject.getId())).thenReturn(mockProject);

        List<Todo> mockTodos = List.of(new Todo(), new Todo());
        Page<Todo> mockPage = new PageImpl<>(mockTodos);

        when(todoRepository.findByProjectIdAndDeletedAtIsNull(eq(mockProject.getId()), any(PageRequest.class)))
                .thenReturn(mockPage);

        TodoResponseDTO result = readTodoService.readAllTodos(mockProject.getId(), 0, jwt);

        assertNotNull(result);
        assertEquals(2, result.getContent().size());
    }


    @Test
    void readAllTodoTest_UserNotFound() {
        when(entityFinderService.findUserByJwt(jwt))
                .thenThrow(new CustomException(ErrorType.UNAUTHORIZED));

        CustomException exception = assertThrows(CustomException.class,
                () -> readTodoService.readAllTodos(mockProject.getId(), 0, jwt)
        );

        assertEquals(ErrorType.UNAUTHORIZED, exception.getErrorType());
    }

    @Test
    void readAllTodoTest_ProjectNotFound() {
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(mock(com.auth0.json.mgmt.users.User.class));
        when(entityFinderService.findProjectById(mockProject.getId()))
                .thenThrow(new CustomException(ErrorType.PROJECT_NOT_FOUND));

        CustomException exception = assertThrows(CustomException.class,
                () -> readTodoService.readAllTodos(mockProject.getId(), 0, jwt)
        );

        assertEquals(ErrorType.PROJECT_NOT_FOUND, exception.getErrorType());
    }

}
