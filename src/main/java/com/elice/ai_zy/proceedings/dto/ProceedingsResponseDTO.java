package com.elice.ai_zy.proceedings.dto;

import com.elice.ai_zy.proceedings.entity.Proceedings;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ProceedingsResponseDTO {
    private List<Proceedings> content;
}
