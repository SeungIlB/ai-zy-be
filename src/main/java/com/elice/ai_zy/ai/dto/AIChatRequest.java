package com.elice.ai_zy.ai.dto;

import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Data
public class AIChatRequest {

    @Schema(description = "SUMMARY_PROCEEDINGS, CREATE_TODO")
    @NotEmpty(message = "Action은 필수 항목입니다.")
    private String action;

    @Schema(description = "프로젝트 아이디")
    @NotEmpty(message = "projectId는 필수 항목입니다.")
    private String projectId;

    @Schema(description = "회의록의 id 혹은 투두 태그", example = "{docId} or 미팅")
    @NotEmpty(message = "Action은 필수 항목입니다.")
    private String tag;

    @Schema(description = "구제척인 코멘트")
    @NotEmpty(message = "rawCommand는 필수 항목입니다.")
    @Size(max = 50, message = "50자 이하로 작성해주세요.")
    private String rawCommand;

    @Builder
    public AIChatRequest(String action, String projectId, String tag, String rawCommand) {
        if (action == null || projectId == null || tag == null || rawCommand == null) {
            throw new CustomException(ErrorType.MISSING_REQUIRED_VALUE);
        }
        this.action = action;
        this.projectId = projectId;
        this.tag = tag;
        this.rawCommand = rawCommand;
    }
}