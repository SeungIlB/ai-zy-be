package com.elice.ai_zy.proceedings.dto;

import com.elice.ai_zy.global.tag.GlobalTag;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class CreateProceedingsDTO extends BaseProceedingsDTO {
    @NotNull(message = "회의록 생성일은 필수 항목입니다.")
    @Schema(description = "회의록 생성일", example = "2025-02-18T14:00:00")
    private LocalDateTime createdAt;

    public CreateProceedingsDTO(String title, String contents, GlobalTag tags, String ownerName, List<String> attendees, LocalDateTime createdAt) {
        super(title, contents, tags, ownerName, attendees);
        this.createdAt = createdAt;
    }
}
