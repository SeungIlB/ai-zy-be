package com.elice.ai_zy.todo.service.impl;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.service.EntityFinderService;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.todo.dto.CreateTodoDTO;
import com.elice.ai_zy.todo.dto.UpdateTodoDTO;
import com.elice.ai_zy.todo.entity.Todo;
import com.elice.ai_zy.todo.repository.TodoRepository;
import com.elice.ai_zy.todo.service.CreateAndUpdateTodoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreateAndUpdateTodoServiceImpl implements CreateAndUpdateTodoService {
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

    @Transactional
    public Todo updateTodo(String todoId, UpdateTodoDTO dto, String projectId, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        Project project = entityFinderService.findProjectById(projectId);
        Todo todo = entityFinderService.findTodoById(todoId);

        entityFinderService.checkTodoBelongsToProject(todo, projectId);

        todo = Todo.builder()
                .id(todo.getId())
                .title(dto.getTitle() != null ? dto.getTitle() : todo.getTitle())
                .state(dto.getState() != null ? dto.getState() : todo.getState())
                .assigneeName(owner.getName())
                .project(project)
                .createdAt(todo.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        Todo updatedTodo = todoRepository.save(todo);
        log.info("Todo 수정 완료: todoId={}", todoId);

        return updatedTodo;
    }
}
