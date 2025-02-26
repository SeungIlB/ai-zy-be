package com.elice.ai_zy.todo.dto;

import com.elice.ai_zy.todo.entity.Todo;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class TodoResponseDTO {
    private List<Todo> content;
}
