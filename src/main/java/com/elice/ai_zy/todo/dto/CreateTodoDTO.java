package com.elice.ai_zy.todo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class CreateTodoDTO extends BaseTodoDTO {
    @NotNull(message = "생성일은 필수입니다.")
    @Schema(description = "회의록 생성일", example = "2025-02-18T14:00:00")
    private LocalDateTime createdAt;

    public CreateTodoDTO(String title, State state, String assigneeName, LocalDateTime now) {
        super(title, state, assigneeName);
        this.createdAt = now;
    }
}

