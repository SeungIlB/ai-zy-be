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
import com.elice.ai_zy.todo.service.impl.ReadTodoServiceImpl;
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
public class RestoreTodoServiceTest {
    @InjectMocks
    private DeleteAndRestoreTodoServiceImpl restoreTodoService;

    @Mock
    private TodoRepository todoRepository;

    @Mock
    private EntityFinderService entityFinderService;

    private CreateTodoDTO createTodoDTO;
    private Project mockProject;
    private User owner;
    private Jwt jwt;
    private Todo todo;

    @BeforeEach
    void setUp() {
        createTodoDTO = new CreateTodoDTO("할 일 제목", State.업무, "김민수", LocalDateTime.now());

        mockProject = new Project();
        mockProject.setId(UUID.randomUUID().toString());
        mockProject.setTitle("테스트 프로젝트");
        mockProject.setDescription("테스트 프로젝트 설명");
        mockProject.setTag(GlobalTag.개발);

        owner = new User();
        owner.setName("김민수");

        jwt = mock(Jwt.class);

        todo = Todo.builder()
                .id(UUID.randomUUID().toString()) // 여기에 ID 추가
                .title(createTodoDTO.getTitle())
                .state(createTodoDTO.getState())
                .assigneeName(owner.getName())
                .project(mockProject)
                .createdAt(LocalDateTime.now())
                .build();
    }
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
