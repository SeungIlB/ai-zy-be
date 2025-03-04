package com.elice.ai_zy.proceedings.service.impl;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.service.EntityFinderService;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.proceedings.dto.ProceedingsResponseDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
import com.elice.ai_zy.proceedings.service.ReadProceedingsService;
import com.elice.ai_zy.projects.entity.Project;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Slf4j
@Service
@RequiredArgsConstructor
public class ReadProceedingsServiceImpl implements ReadProceedingsService {
    private final ProceedingsRepository proceedingsRepository;
    private final EntityFinderService entityFinderService;
    @Value("${pagination.proceedings.page-size}") // 환경 변수에서 가져오도록 수정 (기본값 7)
    private int pageSize;


    @Transactional(readOnly = true)
    public Proceedings readProceedingById(String projectId, String proceedingsId, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        log.info("Proceedings 조회 요청: projectId={}, proceedingsId={}, userId={}", projectId, proceedingsId, owner);
        Project project = entityFinderService.findProjectById(projectId);
        Proceedings proceedings = entityFinderService.findProceedingsById(proceedingsId);

        if (!proceedings.getProject().equals(project)) {
            log.warn("해당 프로젝트의 회의록이 아님: proceedingsId={}, projectId={}", proceedingsId, projectId);
            throw new CustomException(ErrorType.PROJECT_NOT_FOUND);

        }
        return proceedings;
    }

    @Transactional(readOnly = true)
    public ProceedingsResponseDTO readAllProceedings(String projectId, int page, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        log.info("전체 Proceedings 조회 요청: projectId={}, page={}, username={}", projectId, page, owner);
        entityFinderService.findProjectById(projectId);
        PageRequest pageRequest = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Proceedings> proceedingsPage = proceedingsRepository.findByProjectIdAndDeletedAtIsNull(projectId, pageRequest);
        log.info("조회된 Proceedings 개수: {}", proceedingsPage.getNumberOfElements());

        ProceedingsResponseDTO responseDTO = new ProceedingsResponseDTO();
        responseDTO.setContent(proceedingsPage.getContent());

        return responseDTO;
    }
}
