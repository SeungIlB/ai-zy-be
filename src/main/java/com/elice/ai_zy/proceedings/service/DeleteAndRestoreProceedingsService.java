package com.elice.ai_zy.proceedings.service;

import com.elice.ai_zy.proceedings.entity.Proceedings;
import org.springframework.security.oauth2.jwt.Jwt;

public interface DeleteAndRestoreProceedingsService {
    void autoHardDeleteProceedings();
    String deleteProceeding(String proceedingId, String projectId, Jwt jwt);
    Proceedings restoreProceedings(String proceedingId, String projectId, Jwt jwt);
}
