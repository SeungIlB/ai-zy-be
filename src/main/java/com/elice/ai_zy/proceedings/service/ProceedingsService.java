package com.elice.ai_zy.proceedings.service;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.EntityFinderService;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.global.exception.ExceptionHandlerUtil;
import com.elice.ai_zy.proceedings.dto.CreateProceedingsDTO;
import com.elice.ai_zy.proceedings.dto.UpdateProceedingsDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
import com.elice.ai_zy.projects.entity.Project;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProceedingsService {
    private final ProceedingsRepository proceedingsRepository;
    private final EntityFinderService entityFinderService;

    @Transactional
    public Proceedings createProceedings(CreateProceedingsDTO dto, String projectId, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        Project project = entityFinderService.findProjectById(projectId);

        log.info("Proceedings 생성 요청: projectId={}, username={}", projectId, owner.getName());

        Proceedings proceedings = Proceedings.builder()
                .title(dto.getTitle())
                .contents(dto.getContents())
                .tags(dto.getTags())
                .owner(owner.getName())
                .attendeeNames(dto.getAttendees())
                .project(project)
                .createdAt(LocalDateTime.now())
                .build();

        Proceedings savedProceedings = proceedingsRepository.save(proceedings);
        log.info("Proceedings 생성 완료: proceedingsId={}", savedProceedings.getProceedingsId());
        return savedProceedings;
    }

    @Transactional(readOnly = true)
    public Proceedings readProceedingById(String projectId, String proceedingsId) {
        log.info("Proceedings 조회 요청: projectId={}, proceedingsId={}", projectId, proceedingsId);
        Project project = entityFinderService.findProjectById(projectId);
        Proceedings proceedings = entityFinderService.findProceedingsById(proceedingsId);

        if (!proceedings.getProject().equals(project)) {
            log.warn("해당 프로젝트의 회의록이 아님: proceedingsId={}, projectId={}", proceedingsId, projectId);
            throw ExceptionHandlerUtil.logAndThrow("권한 없음: proceedingsId=" + proceedingsId, ErrorType.FORBIDDEN);
        }
        return proceedings;
    }

    @Transactional(readOnly = true)
    public Page<Proceedings> readAllProceedings(String projectId, int page) {
        log.info("전체 Proceedings 조회 요청: projectId={}, page={}", projectId, page);
        entityFinderService.findProjectById(projectId);
        PageRequest pageRequest = PageRequest.of(page, 7, Sort.by(Sort.Direction.ASC, "createdAt"));
        Page<Proceedings> proceedingsPage = proceedingsRepository.findByProjectId(projectId, pageRequest);
        log.info("조회된 Proceedings 개수: {}", proceedingsPage.getNumberOfElements());
        return proceedingsPage;
    }

    @Transactional
    public Proceedings updateProceeding(String proceedingId, UpdateProceedingsDTO dto, String projectId, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        Project project = entityFinderService.findProjectById(projectId);
        Proceedings proceedings = entityFinderService.findProceedingsById(proceedingId);

        if (!proceedings.getProject().getId().equals(projectId)) {
            log.warn("수정 권한 없음: proceedingId={}, 요청한 projectId={}, 실제 projectId={}", proceedingId, projectId, proceedings.getProject().getId());
            throw ExceptionHandlerUtil.logAndThrow("수정 권한 없음: proceedingId=" + proceedingId, ErrorType.FORBIDDEN);
        }

        proceedings = Proceedings.builder()
                .proceedingsId(proceedings.getProceedingsId())
                .title(dto.getTitle() != null ? dto.getTitle() : proceedings.getTitle())
                .contents(dto.getContents() != null ? dto.getContents() : proceedings.getContents())
                .tags(dto.getTags() != null ? dto.getTags() : proceedings.getTags())
                .attendeeNames(dto.getAttendees())
                .owner(owner.getName())
                .project(project)
                .createdAt(proceedings.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        Proceedings updatedProceedings = proceedingsRepository.save(proceedings);
        log.info("Proceedings 수정 완료: proceedingsId={}", updatedProceedings.getProceedingsId());
        return updatedProceedings;
    }

    @Transactional
    public String deleteProceeding(String proceedingId, String projectId) {
        Project project = entityFinderService.findProjectById(projectId);
        Proceedings proceedings = entityFinderService.findProceedingsById(proceedingId);

        proceedingsRepository.delete(proceedings);
        return proceedingId;
    }

}
