package com.elice.ai_zy.todo.service;

import com.elice.ai_zy.todo.dto.CreateTodoDTO;
import com.elice.ai_zy.todo.dto.TodoResponseDTO;
import com.elice.ai_zy.todo.dto.UpdateTodoDTO;
import com.elice.ai_zy.todo.entity.Todo;
import org.springframework.security.oauth2.jwt.Jwt;

public interface CreateAndUpdateTodoService {
    Todo createTodo(CreateTodoDTO dto, String projectId, Jwt jwt);
    Todo updateTodo(String todoId, UpdateTodoDTO dto, String projectId, Jwt jwt);
}

