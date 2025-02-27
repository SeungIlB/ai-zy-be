package com.elice.ai_zy.todo;

import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.todo.dto.CreateTodoDTO;
import com.elice.ai_zy.todo.dto.State;
import com.elice.ai_zy.todo.entity.Todo;
import com.elice.ai_zy.todo.repository.TodoRepository;
import com.elice.ai_zy.global.service.EntityFinderService;
import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.todo.service.impl.CreateAndUpdateTodoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;
import java.time.LocalDateTime;
import java.util.UUID;

import static com.elice.ai_zy.global.tag.GlobalTag.개발;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CreateTodoServiceTest {

    @InjectMocks
    private CreateAndUpdateTodoServiceImpl createAndUpdateTodoService;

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
        mockProject.setTag(개발);

        owner = new User();
        owner.setName("김민수");

        jwt = mock(Jwt.class);
        lenient().when(jwt.getSubject()).thenReturn("user-auth0-id");

        todo = Todo.builder()
                .title(createTodoDTO.getTitle())
                .state(createTodoDTO.getState())
                .assigneeName(owner.getName())
                .project(mockProject)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createTodoTest_Success() {
        // given
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(owner);
        when(entityFinderService.findProjectById("projectId")).thenReturn(mockProject);
        doNothing().when(entityFinderService).validateTodoDto(createTodoDTO);
        when(todoRepository.save(any(Todo.class))).thenReturn(todo);

        // when
        Todo result = createAndUpdateTodoService.createTodo(createTodoDTO, "projectId", jwt);

        // then
        assertNotNull(result);
        assertEquals(createTodoDTO.getTitle(), result.getTitle());
        assertEquals(createTodoDTO.getState(), result.getState());
        assertEquals(owner.getName(), result.getAssigneeName());

        verify(entityFinderService).findUserByJwt(jwt);
        verify(entityFinderService).findProjectById("projectId");
        verify(entityFinderService).validateTodoDto(createTodoDTO);
        verify(todoRepository).save(any(Todo.class));
    }

    @Test
    void createTodoTest_ProjectNotFound() {
        // given
        when(entityFinderService.findUserByJwt(jwt)).thenReturn(owner);
        when(entityFinderService.findProjectById("projectId")).thenThrow(new CustomException(ErrorType.PROJECT_NOT_FOUND));

        // when & then
        CustomException exception = assertThrows(CustomException.class,
                () -> createAndUpdateTodoService.createTodo(createTodoDTO, "projectId", jwt));

        assertEquals(ErrorType.PROJECT_NOT_FOUND, exception.getErrorType());
        verify(entityFinderService).findProjectById("projectId");
    }

    @Test
    void createTodoTest_UserNotFound() {
        // given
        when(entityFinderService.findUserByJwt(jwt)).thenThrow(new CustomException(ErrorType.USER_NOT_FOUND));

        // when & then
        CustomException exception = assertThrows(CustomException.class,
                () -> createAndUpdateTodoService.createTodo(createTodoDTO, "projectId", jwt));

        assertEquals(ErrorType.USER_NOT_FOUND, exception.getErrorType());
        verify(entityFinderService).findUserByJwt(jwt);
    }
}


