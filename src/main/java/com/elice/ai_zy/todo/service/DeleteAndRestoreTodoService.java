package com.elice.ai_zy.todo.service;

import com.elice.ai_zy.todo.entity.Todo;
import org.springframework.security.oauth2.jwt.Jwt;

public interface DeleteAndRestoreTodoService {
    String deleteTodo(String todoId, String projectId, Jwt jwt);
    void autoDeleteExpiredTodos();
    Todo restoreTodo(String todoId, String projectId, Jwt jwt);
}
