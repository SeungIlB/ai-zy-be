package com.elice.ai_zy.todo;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.repository.ProjectRepository;
import com.elice.ai_zy.todo.dto.CreateTodoDTO;
import com.elice.ai_zy.todo.dto.UpdateTodoDTO;
import com.elice.ai_zy.todo.entity.Todo;
import com.elice.ai_zy.todo.repository.TodoRepository;
import com.elice.ai_zy.todo.service.TodoService;
import com.elice.ai_zy.user.service.UserService;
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
import java.util.Collections;
import java.util.Optional;

import static com.elice.ai_zy.todo.dto.State.업무;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserService userService;

    @Mock
    private TodoRepository todoRepository;

    @InjectMocks
    private TodoService todoService;

    private Jwt jwt;
    private User user;
    private Project project;
    private Todo todo;

    @BeforeEach
    void setUp() {
        jwt = mock(Jwt.class);
        user = mock(User.class);

        lenient().when(jwt.getSubject()).thenReturn("auth0|12345");
        lenient().when(user.getName()).thenReturn("testUser");

        project = new Project();
        project.setId("project123");

        todo = Todo.builder()
                .id("todo123")
                .title("Test Todo")
                .state(업무)
                .assigneeName("testUser")
                .project(project)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createTodo_Success() {
        CreateTodoDTO dto = new CreateTodoDTO("New Todo", 업무, "백승일", LocalDateTime.now());

        when(userService.findUserByAuth0Id(jwt.getSubject())).thenReturn(user);
        when(projectRepository.findById("project123")).thenReturn(Optional.of(project));
        when(todoRepository.save(any(Todo.class))).thenReturn(todo);

        Todo createdTodo = todoService.createTodo(dto, "project123", jwt);

        assertNotNull(createdTodo);
        assertEquals("Test Todo", createdTodo.getTitle());
        assertEquals("testUser", createdTodo.getAssigneeName());
    }

    @Test
    void createTodo_UserNotFound() {
        CreateTodoDTO dto = new CreateTodoDTO("New Todo", 업무, "백승일", LocalDateTime.now());

        when(userService.findUserByAuth0Id(jwt.getSubject())).thenReturn(null);

        assertThrows(CustomException.class, () -> todoService.createTodo(dto, "project123", jwt));
    }

    @Test
    void readTodoById_Success() {
        when(projectRepository.findById("project123")).thenReturn(Optional.of(project));
        when(todoRepository.findById("todo123")).thenReturn(Optional.of(todo));

        Todo foundTodo = todoService.readTodoById("project123", "todo123");

        assertNotNull(foundTodo);
        assertEquals("Test Todo", foundTodo.getTitle());
    }

    @Test
    void readAllTodos_Success() {
        PageRequest pageRequest = PageRequest.of(0, 7);
        Page<Todo> todoPage = new PageImpl<>(Collections.singletonList(todo));

        when(projectRepository.findById("project123")).thenReturn(Optional.of(project));
        when(todoRepository.findByProjectId(eq("project123"), any(PageRequest.class))).thenReturn(todoPage);

        Page<Todo> result = todoService.readAllTodos("project123", 0);

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void updateTodo_Success() {
        UpdateTodoDTO dto = new UpdateTodoDTO("Updated Title", 업무, "백승일", LocalDateTime.now());

        when(userService.findUserByAuth0Id(jwt.getSubject())).thenReturn(user);
        when(projectRepository.findById("project123")).thenReturn(Optional.of(project));
        when(todoRepository.findById("todo123")).thenReturn(Optional.of(todo));
        when(todoRepository.save(any(Todo.class))).thenAnswer(invocation -> {
            Todo savedTodo = invocation.getArgument(0);
            return savedTodo;
        });

        Todo updatedTodo = todoService.updateTodo("todo123", dto, "project123", jwt);

        assertNotNull(updatedTodo);
        assertEquals("Updated Title", updatedTodo.getTitle());
    }

    @Test
    void deleteTodo_Success() {
        when(projectRepository.findById("project123")).thenReturn(Optional.of(project));
        when(todoRepository.findById("todo123")).thenReturn(Optional.of(todo));
        doNothing().when(todoRepository).delete(todo);

        String deletedTodoId = todoService.deleteTodo("todo123", "project123");

        assertEquals("todo123", deletedTodoId);
        verify(todoRepository, times(1)).delete(todo);
    }

    @Test
    void createTodo_UserNotFound_ShouldThrowException() {
        CreateTodoDTO dto = new CreateTodoDTO("New Todo", 업무, "백승일", LocalDateTime.now());

        when(userService.findUserByAuth0Id(jwt.getSubject())).thenReturn(null);

        CustomException exception = assertThrows(CustomException.class, () ->
                todoService.createTodo(dto, "project123", jwt));

        assertEquals(ErrorType.UNAUTHORIZED, exception.getErrorType());
    }

    @Test
    void createTodo_ProjectNotFound_ShouldThrowException() {
        CreateTodoDTO dto = new CreateTodoDTO("New Todo", 업무, "백승일", LocalDateTime.now());

        when(userService.findUserByAuth0Id(jwt.getSubject())).thenReturn(user);
        when(projectRepository.findById("invalid_project")).thenReturn(Optional.empty());

        CustomException exception = assertThrows(CustomException.class, () ->
                todoService.createTodo(dto, "invalid_project", jwt));

        assertEquals(ErrorType.PROJECT_NOT_FOUND, exception.getErrorType());
    }

    @Test
    void updateTodo_UserNotFound_ShouldThrowException() {
        UpdateTodoDTO dto = new UpdateTodoDTO("Updated Title", 업무, "백승일", LocalDateTime.now());

        when(userService.findUserByAuth0Id(jwt.getSubject())).thenReturn(null);

        CustomException exception = assertThrows(CustomException.class, () ->
                todoService.updateTodo("todo123", dto, "project123", jwt));

        assertEquals(ErrorType.UNAUTHORIZED, exception.getErrorType());
    }

    @Test
    void updateTodo_ProjectNotFound_ShouldThrowException() {
        UpdateTodoDTO dto = new UpdateTodoDTO("Updated Title", 업무, "백승일", LocalDateTime.now());

        when(userService.findUserByAuth0Id(jwt.getSubject())).thenReturn(user);
        when(projectRepository.findById("invalid_project")).thenReturn(Optional.empty());

        CustomException exception = assertThrows(CustomException.class, () ->
                todoService.updateTodo("todo123", dto, "invalid_project", jwt));

        assertEquals(ErrorType.PROJECT_NOT_FOUND, exception.getErrorType());
    }
}
