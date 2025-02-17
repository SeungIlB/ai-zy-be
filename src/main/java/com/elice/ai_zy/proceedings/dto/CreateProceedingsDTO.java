package com.elice.ai_zy.proceedings.dto;

import com.auth0.json.mgmt.users.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class CreateProceedingsDTO {

    @Schema(description = "회의록 제목", example = "2025년 2월 18일 회의")
    private String title;
    @Schema(description = "회의록 내용", example = "이번 회의에서는 프로젝트 진행 상황이 논의되었습니다.")
    private String contents;
    @Schema(description = "회의록 태그", example = "개발")
    private ProceedingsTags tags;
    @Schema(description = "")
    private String ownerName;
    @Schema(description = "참석자 목록", example = "[윤석열, 이재명, 안철수]")
    private List<String> attendees;
    @Schema(description = "회의록 생성일", example = "2025-02-18T14:00:00")
    private LocalDateTime createdAt;
}
