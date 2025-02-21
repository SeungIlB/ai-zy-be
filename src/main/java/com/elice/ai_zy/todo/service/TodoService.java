package com.elice.ai_zy.todo.service;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.EntityFinderService;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.global.exception.ExceptionHandlerUtil;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.todo.dto.CreateTodoDTO;
import com.elice.ai_zy.todo.dto.UpdateTodoDTO;
import com.elice.ai_zy.todo.entity.Todo;
import com.elice.ai_zy.todo.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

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
    public Todo readTodoById(String projectId, String todoId) {
        log.info("Todo 조회 요청: projectId={}, todoId={}", projectId, todoId);
        Project project = entityFinderService.findProjectById(projectId);
        Todo todo = entityFinderService.findTodoById(todoId);

        if (!todo.getProject().equals(project)) {
            throw ExceptionHandlerUtil.logAndThrow(
                    "해당 프로젝트의 Todo가 아님: todoId=" + todoId + ", projectId=" + projectId,
                    ErrorType.FORBIDDEN
            );
        }

        return todo;
    }

    @Transactional(readOnly = true)
    public Page<Todo> readAllTodos(String projectId, int page) {
        log.info("전체 Todo 조회 요청: projectId={}, page={}", projectId, page);
        entityFinderService.findProjectById(projectId);

        PageRequest pageRequest = PageRequest.of(page, 7, Sort.by(Sort.Direction.ASC, "createdAt"));
        Page<Todo> todoPage = todoRepository.findByProjectId(projectId, pageRequest);

        log.info("조회된 Todo 개수: {}", todoPage.getNumberOfElements());
        return todoPage;
    }

    @Transactional
    public Todo updateTodo(String todoId, UpdateTodoDTO dto, String projectId, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        Project project = entityFinderService.findProjectById(projectId);
        Todo todo = entityFinderService.findTodoById(todoId);

        if (!todo.getProject().getId().equals(projectId)) {
            throw ExceptionHandlerUtil.logAndThrow(
                    "수정 권한 없음: todoId=" + todoId + ", 요청한 projectId=" + projectId,
                    ErrorType.FORBIDDEN
            );
        }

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
    public String deleteTodo(String todoId, String projectId) {
        log.info("Todo 삭제 요청: todoId={}, projectId={}", todoId, projectId);
        entityFinderService.findProjectById(projectId);
        Todo todo = entityFinderService.findTodoById(todoId);

        todoRepository.delete(todo);
        log.info("Todo 삭제 완료: todoId={}", todoId);

        return todoId;
    }
}
