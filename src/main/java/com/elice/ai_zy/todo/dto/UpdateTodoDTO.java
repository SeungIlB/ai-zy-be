package com.elice.ai_zy.todo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import javax.validation.constraints.Size;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateTodoDTO {
    @NotBlank(message = "Todo 제목은 필수입니다.")
    @Size(max = 255, message = "Todo 제목은 최대 255자까지 가능합니다.")
    @Schema(description = "Todo 제목", example = "2025년 2월 18일 일감")
    private String title;

    @NotNull(message = "상태는 필수입니다.")
    @Schema(description = "상태", example = "프로젝트")
    private State state;

    @NotBlank(message = "담당자는 필수입니다.")
    @Size(max = 100, message = "담당자 이름은 최대 100자까지 가능합니다.")
    @Schema(description = "담당자", example = "김민수")
    private String assigneeName;

    @NotNull(message = "수정일은 필수입니다.")
    @Schema(description = "수정일", example = "2025-02-18T14:00:00")
    private LocalDateTime updatedAt;
}