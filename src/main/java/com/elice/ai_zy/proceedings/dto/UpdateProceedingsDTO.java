package com.elice.ai_zy.proceedings.dto;


import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.user.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
@AllArgsConstructor
public class UpdateProceedingsDTO {
    @Schema(description = "회의록 제목", example = "2025년 2월 18일 회의")
    private String title;
    @Schema(description = "회의록 내용", example = "이번 회의에서는 프로젝트 진행 상황이 논의되었습니다.")
    private String contents;
    @Schema(description = "회의록 태그", example = "개발")
    private ProceedingsTags tags;
    @Schema(description = "회의록 생성자", example = "윤석열")
    private User owner;
    @Schema(description = "프로젝트 ID", example = "UUID값")
    private String projectId;
    @Schema(description = "참석자", example = "[윤석열, 이재명, 안철수, 박근혜]")
    private List<String> attendees;
    @Schema(description = "회의록 수정일", example = "2025-02-18T14:00:00")
    private LocalDateTime updatedAt;
}
