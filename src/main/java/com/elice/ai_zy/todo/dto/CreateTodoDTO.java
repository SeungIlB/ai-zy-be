package com.elice.ai_zy.todo.dto;

import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.todo.entity.Todo;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateTodoDTO {
    @Schema(description = "Todo 제목", example = "2025년 2월 18일 일감")
    private String title;

    @Schema(description = "Todo 내용", example = "CRUD 구현")
    private String content;

    @Schema(description = "상태", example = "프로젝트")
    private State state;

    @Schema(description = "담당자", example = "윤석열")
    private String assigneeName;

    @Schema(description = "회의록 생성일", example = "2025-02-18T14:00:00")
    private LocalDateTime createdAt;
}
