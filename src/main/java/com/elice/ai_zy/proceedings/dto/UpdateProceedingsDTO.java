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
public class UpdateProceedingsDTO extends BaseProceedingsDTO {
    @NotNull(message = "회의록 수정일은 필수 항목입니다.")
    @Schema(description = "회의록 수정일", example = "2025-02-18T14:00:00")
    private LocalDateTime updatedAt;

    public <E> UpdateProceedingsDTO(String title, String contents, GlobalTag tags, String ownerName, List<String> attendees, LocalDateTime now) {
        super(title, contents, tags, ownerName, attendees);
        this.updatedAt = now;
    }
}
