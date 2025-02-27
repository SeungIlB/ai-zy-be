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

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReadTodoServiceTest {
    @InjectMocks
    private ReadTodoServiceImpl readTodoService;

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

        List<Todo> mockTodos = List.of(new Todo(), new Todo()); // Mock 데이터 (2개의 Todo)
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
