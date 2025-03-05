package com.elice.ai_zy.todo;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.service.EntityFinderService;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.todo.dto.CreateTodoDTO;
import com.elice.ai_zy.todo.dto.State;
import com.elice.ai_zy.todo.entity.Todo;
import com.elice.ai_zy.todo.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.springframework.security.oauth2.jwt.Jwt;
import java.time.LocalDateTime;
import java.util.UUID;
import static com.elice.ai_zy.global.tag.GlobalTag.개발;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

abstract class BaseTodoServiceTest {
    @Mock
    protected TodoRepository todoRepository;

    @Mock
    protected EntityFinderService entityFinderService;

    protected CreateTodoDTO createTodoDTO;
    protected Project mockProject;
    protected User owner;
    protected Jwt jwt;
    protected Todo todo;

    @BeforeEach
    void commonSetUp() {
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
                .id(UUID.randomUUID().toString())
                .title(createTodoDTO.getTitle())
                .state(createTodoDTO.getState())
                .assigneeName(owner.getName())
                .project(mockProject)
                .build();
    }
}
