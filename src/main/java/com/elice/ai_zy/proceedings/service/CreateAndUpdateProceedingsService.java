package com.elice.ai_zy.proceedings.service;

import com.elice.ai_zy.proceedings.dto.CreateProceedingsDTO;
import com.elice.ai_zy.proceedings.dto.UpdateProceedingsDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import org.springframework.security.oauth2.jwt.Jwt;

public interface CreateAndUpdateProceedingsService {
    Proceedings createProceedings(CreateProceedingsDTO dto, String projectId, Jwt jwt);
    Proceedings updateProceeding(String proceedingId, UpdateProceedingsDTO dto, String projectId, Jwt jwt);
}
