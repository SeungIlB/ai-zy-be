package com.elice.ai_zy.proceedings.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class UpdateProceedingsDTO {
    @NotEmpty(message = "회의록 제목은 필수 항목입니다.")
    @Size(min = 1, max = 100, message = "회의록 제목은 1자 이상, 100자 이하로 입력해야 합니다.")
    @Schema(description = "회의록 제목", example = "2025년 2월 18일 회의")
    private String title;

    @NotEmpty(message = "회의록 내용은 필수 항목입니다.")
    @Size(min = 10, message = "회의록 내용은 최소 10자 이상이어야 합니다.")
    @Schema(description = "회의록 내용", example = "이번 회의에서는 프로젝트 진행 상황이 논의되었습니다.")
    private String contents;

    @Schema(description = "회의록 태그", example = "개발")
    private ProceedingsTags tags;

    @NotEmpty(message = "작성자 이름은 필수 항목입니다.")
    @Schema(description = "작성자 이름", example = "김민수")
    private String ownerName;

    @Size(min = 1, message = "참석자는 최소 1명 이상이어야 합니다.")
    @Schema(description = "참석자", example = "[김민수, 박수빈]")
    private List<String> attendees;

    @NotNull(message = "회의록 수정일은 필수 항목입니다.")
    @Schema(description = "회의록 수정일", example = "2025-02-18T14:00:00")
    private LocalDateTime updatedAt;
}
