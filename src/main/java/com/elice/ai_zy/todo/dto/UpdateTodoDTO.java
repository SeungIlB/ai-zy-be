package com.elice.ai_zy.todo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class UpdateTodoDTO extends BaseTodoDTO {
    @NotNull(message = "수정일은 필수입니다.")
    @Schema(description = "수정일", example = "2025-02-18T14:00:00")
    private LocalDateTime updatedAt;

    public UpdateTodoDTO(String title, State state, String assigneeName, LocalDateTime updatedAt) {
        super(title, state, assigneeName);
        this.updatedAt = updatedAt;
    }
}