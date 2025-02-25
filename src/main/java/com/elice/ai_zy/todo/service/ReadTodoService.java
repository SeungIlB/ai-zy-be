package com.elice.ai_zy.todo.service;

import com.elice.ai_zy.todo.dto.TodoResponseDTO;
import com.elice.ai_zy.todo.entity.Todo;
import org.springframework.security.oauth2.jwt.Jwt;

public interface ReadTodoService {
    Todo readTodoById(String projectId, String todoId, Jwt jwt);
    TodoResponseDTO readAllTodos(String projectId, int page, Jwt jwt);
}
