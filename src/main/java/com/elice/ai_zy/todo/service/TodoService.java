package com.elice.ai_zy.todo.service;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.global.service.EntityFinderService;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.todo.dto.CreateTodoDTO;
import com.elice.ai_zy.todo.dto.TodoResponseDTO;
import com.elice.ai_zy.todo.dto.UpdateTodoDTO;
import com.elice.ai_zy.todo.entity.Todo;
import com.elice.ai_zy.todo.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TodoService {
    private final TodoRepository todoRepository;
    private final EntityFinderService entityFinderService;

    @Transactional
    public Todo createTodo(CreateTodoDTO dto, String projectId, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        Project project = entityFinderService.findProjectById(projectId);
        entityFinderService.validateTodoDto(dto);

        log.info("Todo 생성 요청: projectId={}, username={}", projectId, owner.getName());

        Todo todo = Todo.builder()
                .title(dto.getTitle())
                .state(dto.getState())
                .assigneeName(owner.getName())
                .project(project)
                .createdAt(LocalDateTime.now())
                .build();

        Todo savedTodo = todoRepository.save(todo);
        log.info("Todo 생성 완료: todoId={}", savedTodo.getId());

        return savedTodo;
    }

    @Transactional(readOnly = true)
    public Todo readTodoById(String projectId, String todoId, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        log.info("Todo 조회 요청: projectId={}, todoId={}, username={}", projectId, todoId, owner);
        Project project = entityFinderService.findProjectById(projectId);
        Todo todo = entityFinderService.findTodoById(todoId);
        entityFinderService.checkTodoBelongsToProject(todo, projectId);

        return todo;
    }

    @Transactional(readOnly = true)
    public TodoResponseDTO readAllTodos(String projectId, int page, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        log.info("전체 Todo 조회 요청: projectId={}, page={}, username={}", projectId, page, owner);
        entityFinderService.findProjectById(projectId);

        PageRequest pageRequest = PageRequest.of(page, 7, Sort.by(Sort.Direction.ASC, "createdAt"));
        Page<Todo> todoPage = todoRepository.findByProjectId(projectId, pageRequest);

        log.info("조회된 Todo 개수: {}", todoPage.getNumberOfElements());

        TodoResponseDTO responseDTO = new TodoResponseDTO();
        responseDTO.setContent(todoPage.getContent()); // Page에서 content만 추출하여 DTO에 설정

        return responseDTO;
    }


    @Transactional
    public Todo updateTodo(String todoId, UpdateTodoDTO dto, String projectId, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        Project project = entityFinderService.findProjectById(projectId);
        Todo todo = entityFinderService.findTodoById(todoId);

        entityFinderService.checkTodoBelongsToProject(todo, projectId);

        todo = Todo.builder()
                .id(todo.getId())
                .title(dto.getTitle() != null ? dto.getTitle() : todo.getTitle())
                .state(dto.getState())
                .assigneeName(owner.getName())
                .project(project)
                .createdAt(todo.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        Todo updatedTodo = todoRepository.save(todo);
        log.info("Todo 수정 완료: todoId={}", todoId);

        return updatedTodo;
    }

    @Transactional
    public String deleteTodo(String todoId, String projectId, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        Project project = entityFinderService.findProjectById(projectId);
        Todo todo = entityFinderService.findTodoById(todoId);
        log.info("Todo 소프트 삭제 요청: todoId={}, projectId={}, username={}", todoId, projectId, owner);


        Todo updatedTodo = Todo.builder()
                .id(todo.getId())
                .title(todo.getTitle())
                .state(todo.getState())
                .assigneeName(todo.getAssigneeName())
                .project(todo.getProject())
                .createdAt(todo.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .deletedAt(LocalDateTime.now())
                .build();

        todoRepository.save(updatedTodo);
        log.info("Todo 소프트 삭제 완료: todoId={}", todoId);

        return todoId;
    }

    @Scheduled(cron = "0 0 3 * * ?") // 매일 새벽 3시에 실행
    @Transactional
    public void autoDeleteExpiredTodos() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(7);
        List<Todo> expiredTodos = todoRepository.findAllByDeletedAtBefore(cutoffDate);

        if (!expiredTodos.isEmpty()) {
            log.info("하드 삭제할 Todo 개수: {}", expiredTodos.size());
            todoRepository.deleteAll(expiredTodos);
        }
    }

    @Transactional
    public Todo restoreTodo(String todoId, String projectId, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        Project project = entityFinderService.findProjectById(projectId);
        Todo todo = entityFinderService.findTodoById(todoId);
        log.info("Todo 복구 요청: todoId={}, projectId={}, username={}", todoId, projectId, owner);

        entityFinderService.validateTodoRestoration(todo);

        Todo restoredTodo = Todo.builder()
                .id(todo.getId())
                .title(todo.getTitle())
                .state(todo.getState())
                .assigneeName(todo.getAssigneeName())
                .project(todo.getProject())
                .createdAt(todo.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .deletedAt(null)
                .build();

        todoRepository.save(restoredTodo);
        log.info("Todo 복구 완료: todoId={}", todoId);

        return restoredTodo;
    }
}
