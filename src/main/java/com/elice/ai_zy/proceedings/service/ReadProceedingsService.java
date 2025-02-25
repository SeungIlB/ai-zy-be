package com.elice.ai_zy.proceedings.service;

import com.elice.ai_zy.proceedings.dto.ProceedingsResponseDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import org.springframework.security.oauth2.jwt.Jwt;

public interface ReadProceedingsService {
    Proceedings readProceedingById(String projectId, String proceedingsId, Jwt jwt);
    ProceedingsResponseDTO readAllProceedings(String projectId, int page, Jwt jwt);
}
