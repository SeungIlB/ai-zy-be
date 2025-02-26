//package com.elice.ai_zy.todo;
//
//import com.auth0.json.mgmt.users.User;
//import com.elice.ai_zy.global.exception.CustomException;
//import com.elice.ai_zy.global.service.EntityFinderService;
//import com.elice.ai_zy.global.exception.ErrorType;
//import com.elice.ai_zy.projects.entity.Project;
//import com.elice.ai_zy.projects.repository.ProjectRepository;
//import com.elice.ai_zy.todo.dto.CreateTodoDTO;
//import com.elice.ai_zy.todo.dto.TodoResponseDTO;
//import com.elice.ai_zy.todo.dto.UpdateTodoDTO;
//import com.elice.ai_zy.todo.entity.Todo;
//import com.elice.ai_zy.todo.repository.TodoRepository;
//import com.elice.ai_zy.todo.service.TodoService;
//import com.elice.ai_zy.user.service.impl.UserService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageImpl;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.security.oauth2.jwt.Jwt;
//
//import java.time.LocalDateTime;
//import java.util.Collections;
//import java.util.Optional;
//
//import static com.elice.ai_zy.proceedings.dto.ProceedingsTags.일반;
//import static com.elice.ai_zy.todo.dto.State.개인;
//import static com.elice.ai_zy.todo.dto.State.업무;
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class TodoServiceTest {
//
//    @Mock
//    private ProjectRepository projectRepository;
//
//    @Mock
//    private UserService userService;
//
//    @Mock
//    private TodoRepository todoRepository;
//
//    @Mock
//    private EntityFinderService entityFinderService;
//
//    @InjectMocks
//    private TodoService todoService;
//
//    private Jwt jwt;
//    private User user;
//    private Project project;
//    private Todo todo;
//
//    @BeforeEach
//    void setUp() {
//        jwt = mock(Jwt.class);
//        user = mock(User.class);
//
//        project = new Project();
//        project.setId("project123");
//
//        todo = Todo.builder()
//                .id("todo123")
//                .title("Test Todo")
//                .state(업무)
//                .assigneeName("testUser")
//                .project(project)
//                .createdAt(LocalDateTime.now())
//                .build();
//    }
//
//    // create
//
//    @Test
//    void createTodo_Success() {
//        CreateTodoDTO dto = new CreateTodoDTO("New Todo", 업무, "백승일", LocalDateTime.now());
//
//        when(entityFinderService.findUserByJwt(jwt)).thenReturn(user);  // Mock User retrieval
//        when(entityFinderService.findProjectById("project123")).thenReturn(project);  // Mock Project retrieval
//        when(todoRepository.save(any(Todo.class))).thenReturn(todo);  // Mock saving Todo
//
//        Todo createdTodo = todoService.createTodo(dto, "project123", jwt);
//
//        assertNotNull(createdTodo);
//        assertEquals("Test Todo", createdTodo.getTitle());
//        assertEquals("testUser", createdTodo.getAssigneeName());
//    }
//
//
//    @Test
//    void createTodo_UserNotFound() {
//        CreateTodoDTO dto = new CreateTodoDTO("New Todo", 업무, "백승일", LocalDateTime.now());
//
//        lenient().when(jwt.getSubject()).thenReturn("auth0|123");
//        lenient().when(entityFinderService.findUserByJwt(jwt)).thenThrow(new CustomException(ErrorType.USER_NOT_FOUND));
//
//        CustomException exception = assertThrows(CustomException.class, () -> todoService.createTodo(dto, "project123", jwt));
//
//        assertEquals(ErrorType.USER_NOT_FOUND, exception.getErrorType());
//    }
//
//    @Test
//    void createTodo_UserNotFound_ShouldThrowException() {
//        CreateTodoDTO dto = new CreateTodoDTO("New Todo", 업무, "백승일", LocalDateTime.now());
//
//        when(entityFinderService.findUserByJwt(jwt)).thenThrow(new CustomException(ErrorType.USER_NOT_FOUND));
//
//        CustomException exception = assertThrows(CustomException.class, () ->
//                todoService.createTodo(dto, "project123", jwt));
//
//        assertEquals(ErrorType.USER_NOT_FOUND, exception.getErrorType());
//    }
//
//    @Test
//    void createTodo_ProjectNotFound_ShouldThrowException() {
//        CreateTodoDTO dto = new CreateTodoDTO("New Todo", 업무, "백승일", LocalDateTime.now());
//
//        when(entityFinderService.findUserByJwt(jwt)).thenReturn(mock(User.class)); // 정상적인 사용자 반환
//        when(entityFinderService.findProjectById("invalid_project")).thenThrow(new CustomException(ErrorType.PROJECT_NOT_FOUND));
//
//        CustomException exception = assertThrows(CustomException.class, () ->
//                todoService.createTodo(dto, "invalid_project", jwt));
//
//        assertEquals(ErrorType.PROJECT_NOT_FOUND, exception.getErrorType());
//    }
//
//    @Test
//    void createTodo_InvalidData_ShouldThrowException() {
//        CreateTodoDTO invalidDto = new CreateTodoDTO("", null, "", null); // 유효하지 않은 데이터
//
//        when(entityFinderService.findUserByJwt(jwt)).thenReturn(user);
//        when(entityFinderService.findProjectById("project123")).thenReturn(project);
//
//        // Add mock behavior for todoRepository.save() to return a valid Todo object
//        Todo mockTodo = Todo.builder()
//                .title("Test Todo")
//                .state(업무)
//                .assigneeName("testUser")
//                .project(project)
//                .createdAt(LocalDateTime.now())
//                .build();
//
//        when(todoRepository.save(any(Todo.class))).thenReturn(mockTodo);
//
//        CustomException exception = assertThrows(CustomException.class, () ->
//                todoService.createTodo(invalidDto, "project123", jwt));
//
//        assertEquals(ErrorType.INVALID_TODO_DTO, exception.getErrorType());
//    }
//
//
//    // read
//
//    @Test
//    void readTodoById_Success() {
//        when(entityFinderService.findUserByJwt(jwt)).thenReturn(user);
//        when(entityFinderService.findProjectById("project123")).thenReturn(project);
//        when(entityFinderService.findTodoById("todo123")).thenReturn(todo);
//        doNothing().when(entityFinderService).checkTodoBelongsToProject(todo, "project123");
//
//        lenient().when(jwt.getSubject()).thenReturn("auth0|123");
//
//        Todo foundTodo = todoService.readTodoById("project123", "todo123", jwt);
//
//        assertNotNull(foundTodo, "Todo should not be null");
//        assertEquals("Test Todo", foundTodo.getTitle(), "Title should match");
//        assertEquals(project, foundTodo.getProject(), "Project should match");
//    }
//
//
//
//    @Test
//    void readAllTodos_Success() {
//        PageRequest pageRequest = PageRequest.of(0, 7);
//        Page<Todo> todoPage = new PageImpl<>(Collections.singletonList(todo));
//
//        lenient().when(entityFinderService.findUserByJwt(jwt)).thenReturn(user);
//        lenient().when(projectRepository.findById("project123")).thenReturn(Optional.of(project));
//        lenient().when(todoRepository.findByProjectId(eq("project123"), any(PageRequest.class))).thenReturn(todoPage);
//
//        TodoResponseDTO result = todoService.readAllTodos("project123", 0, jwt);
//
//        assertEquals(1, result.getContent().size());
//    }
//
//    @Test
//    void readTodoById_TodoNotFound_ShouldThrowException() {
//        when(entityFinderService.findUserByJwt(jwt)).thenReturn(user);
//        when(entityFinderService.findProjectById("project123")).thenReturn(project);
//        when(entityFinderService.findTodoById("invalid_todo"))
//                .thenThrow(new CustomException(ErrorType.TODO_NOT_FOUND));
//
//        CustomException exception = assertThrows(CustomException.class, () ->
//                todoService.readTodoById("project123", "invalid_todo", jwt));
//
//        assertEquals(ErrorType.TODO_NOT_FOUND, exception.getErrorType());
//    }
//
//    @Test
//    void readAllTodos_NoData_ShouldReturnEmptyPage() {
//        PageRequest pageRequest = PageRequest.of(0, 7);
//        Page<Todo> emptyPage = new PageImpl<>(Collections.emptyList());
//
//        when(entityFinderService.findUserByJwt(jwt)).thenReturn(user);
//        when(entityFinderService.findProjectById("project123")).thenReturn(project);
//        when(todoRepository.findByProjectId(eq("project123"), any(PageRequest.class)))
//                .thenReturn(emptyPage);
//
//        TodoResponseDTO result = todoService.readAllTodos("project123", 0, jwt);
//
//        assertNotNull(result);
//        assertEquals(0, result.getContent().size(), "총 Todo 개수는 0이어야 합니다.");
//    }
//
//
//    // update
//
//    @Test
//    void updateTodo_Success() {
//        User mockUser = mock(User.class);
//        when(entityFinderService.findUserByJwt(jwt)).thenReturn(mockUser);
//        when(mockUser.getName()).thenReturn("updatedUser"); // mockUser의 getName() 호출 시 "updatedUser" 반환
//
//        when(entityFinderService.findProjectById("project123")).thenReturn(project);
//        when(entityFinderService.findTodoById("todo123")).thenReturn(todo);
//        doNothing().when(entityFinderService).checkTodoBelongsToProject(todo, "project123");
//
//        lenient().when(jwt.getSubject()).thenReturn("auth0|123");
//
//        UpdateTodoDTO dto = new UpdateTodoDTO(
//                "Updated Test Todo", // title
//                개인,                 // state
//                "updatedUser",        // assigneeName
//                LocalDateTime.now()   // updatedAt
//        );
//
//        when(todoRepository.save(any(Todo.class))).thenAnswer(invocation -> {
//            Todo updatedTodo = invocation.getArgument(0);
//            return Todo.builder()
//                    .id(updatedTodo.getId())
//                    .title(updatedTodo.getTitle())
//                    .state(updatedTodo.getState())
//                    .assigneeName(updatedTodo.getAssigneeName())
//                    .project(updatedTodo.getProject())
//                    .createdAt(updatedTodo.getCreatedAt())
//                    .updatedAt(LocalDateTime.now()) // 업데이트 시간 설정
//                    .build();
//        });
//
//        Todo updatedTodo = todoService.updateTodo("todo123", dto, "project123", jwt);
//
//        assertNotNull(updatedTodo, "Todo should not be null");
//        assertEquals("Updated Test Todo", updatedTodo.getTitle(), "Title should be updated");
//        assertEquals("updatedUser", updatedTodo.getAssigneeName(), "Assignee name should be updated");
//        assertEquals(개인, updatedTodo.getState(), "State should be updated");
//        assertNotNull(updatedTodo.getUpdatedAt(), "UpdatedAt should be set");
//    }
//
//    @Test
//    void updateTodo_UserNotFound_ShouldThrowException() {
//        UpdateTodoDTO dto = new UpdateTodoDTO("Updated Title", 업무, "백승일", LocalDateTime.now());
//
//        when(entityFinderService.findUserByJwt(jwt)).thenThrow(new CustomException(ErrorType.USER_NOT_FOUND));
//
//        CustomException exception = assertThrows(CustomException.class, () ->
//                todoService.updateTodo("todo123", dto, "project123", jwt));
//
//        assertEquals(ErrorType.USER_NOT_FOUND, exception.getErrorType());
//    }
//
//
//    @Test
//    void updateTodo_ProjectNotFound_ShouldThrowException() {
//        UpdateTodoDTO dto = new UpdateTodoDTO("Updated Title", 업무, "백승일", LocalDateTime.now());
//
//        when(entityFinderService.findUserByJwt(jwt)).thenReturn(mock(User.class)); // 정상적인 사용자 반환
//        when(entityFinderService.findProjectById("invalid_project")).thenThrow(new CustomException(ErrorType.PROJECT_NOT_FOUND));
//
//        CustomException exception = assertThrows(CustomException.class, () ->
//                todoService.updateTodo("todo123", dto, "invalid_project", jwt));
//
//        assertEquals(ErrorType.PROJECT_NOT_FOUND, exception.getErrorType());
//    }
//
//    @Test
//    void updateTodo_NullDto_ShouldThrowException() {
//        when(entityFinderService.findUserByJwt(jwt)).thenReturn(user);
//        when(entityFinderService.findProjectById("project123")).thenReturn(project);
//        when(entityFinderService.findTodoById("todo123")).thenReturn(todo);
//
//        CustomException exception = assertThrows(CustomException.class, () ->
//                todoService.updateTodo("todo123", null, "project123", jwt));
//
//        assertEquals(ErrorType.INVALID_INPUT, exception.getErrorType());
//    }
//
//
//    // delete
//    @Test
//    void deleteTodo_Success() {
//        User mockUser = mock(User.class);
//        when(entityFinderService.findUserByJwt(jwt)).thenReturn(mockUser);
//        when(entityFinderService.findProjectById("project123")).thenReturn(project);
//        when(entityFinderService.findTodoById("todo123")).thenReturn(todo); // Todo 찾기
//
//        doNothing().when(todoRepository).delete(todo);
//
//        String deletedTodoId = todoService.deleteTodo("todo123", "project123", jwt);
//
//        assertEquals("todo123", deletedTodoId, "삭제된 Todo ID가 일치해야 합니다.");
//        verify(todoRepository, times(1)).delete(todo); // todoRepository.delete()가 한 번 호출되었는지 확인
//    }
//
//    @Test
//    void deleteTodo_TodoNotFound_ShouldThrowException() {
//        when(entityFinderService.findUserByJwt(jwt)).thenReturn(user);
//        when(entityFinderService.findProjectById("project123")).thenReturn(project);
//        when(entityFinderService.findTodoById("invalid_todo"))
//                .thenThrow(new CustomException(ErrorType.TODO_NOT_FOUND));
//
//        CustomException exception = assertThrows(CustomException.class, () ->
//                todoService.deleteTodo("invalid_todo", "project123", jwt));
//
//        assertEquals(ErrorType.TODO_NOT_FOUND, exception.getErrorType());
//    }
//
//}
