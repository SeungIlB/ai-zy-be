package com.elice.ai_zy.todo.service.impl;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.service.EntityFinderService;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.todo.entity.Todo;
import com.elice.ai_zy.todo.repository.TodoRepository;
import com.elice.ai_zy.todo.service.DeleteAndRestoreTodoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
@Slf4j
@Service
@RequiredArgsConstructor
public class DeleteAndRestoreTodoServiceImpl implements DeleteAndRestoreTodoService {
    private final TodoRepository todoRepository;
    private final EntityFinderService entityFinderService;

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
                .updatedAt(todo.getUpdatedAt())
                .deletedAt(LocalDateTime.now())
                .build();

        todoRepository.save(updatedTodo);
        log.info("Todo 소프트 삭제 완료: todoId={}", todoId);

        return todoId;
    }

    @Scheduled(cron = "0 0 3 * * ?")
    @Async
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
