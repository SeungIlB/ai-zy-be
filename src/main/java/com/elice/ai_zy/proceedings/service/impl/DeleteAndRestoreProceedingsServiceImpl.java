package com.elice.ai_zy.proceedings.service.impl;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.service.EntityFinderService;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
import com.elice.ai_zy.proceedings.service.DeleteAndRestoreProceedingsService;
import com.elice.ai_zy.projects.entity.Project;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
@Slf4j
@Service
@RequiredArgsConstructor
public class DeleteAndRestoreProceedingsServiceImpl implements DeleteAndRestoreProceedingsService {
    private final ProceedingsRepository proceedingsRepository;
    private final EntityFinderService entityFinderService;

    @Scheduled(cron = "0 0 3 * * ?") // 매일 새벽 3시 실행
    @Transactional
    public void autoHardDeleteProceedings() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(7);
        List<Proceedings> expiredProceedings = proceedingsRepository.findAllByDeletedAtBefore(cutoffDate);

        if (!expiredProceedings.isEmpty()) {
            log.info("하드 삭제할 회의록 개수: {}", expiredProceedings.size());
            proceedingsRepository.deleteAll(expiredProceedings);
        }
    }

    public String deleteProceeding(String proceedingId, String projectId, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        Project project = entityFinderService.findProjectById(projectId);
        Proceedings proceedings = entityFinderService.findProceedingsById(proceedingId);
        entityFinderService.alreadyDeleted(proceedings);

        log.info("Proceedings 삭제: projectId={}, proceedingsId={}, username={}", projectId, proceedingId, owner);

        proceedings = Proceedings.builder()
                .proceedingsId(proceedings.getProceedingsId())
                .title(proceedings.getTitle())
                .contents(proceedings.getContents())
                .tags(proceedings.getTags())
                .attendeeNames(proceedings.getAttendeeNames())
                .owner(proceedings.getOwner())
                .project(proceedings.getProject())
                .createdAt(proceedings.getCreatedAt())
                .updatedAt(proceedings.getUpdatedAt())
                .deletedAt(LocalDateTime.now())
                .build();

        proceedingsRepository.save(proceedings);

        return proceedingId;
    }

    @Transactional
    public Proceedings restoreProceedings(String proceedingId, String projectId, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        Project project = entityFinderService.findProjectById(projectId);
        Proceedings proceedings = entityFinderService.findProceedingsById(proceedingId);
        entityFinderService.alreadyDeleted(proceedings);

        log.info("Proceedings 복구: projectId={}, proceedingsId={}, username={}", projectId, proceedingId, owner);

        Proceedings updatedProceedings = Proceedings.builder()
                .proceedingsId(proceedings.getProceedingsId())
                .title(proceedings.getTitle())
                .contents(proceedings.getContents())
                .tags(proceedings.getTags())
                .attendeeNames(proceedings.getAttendeeNames())
                .owner(proceedings.getOwner())
                .project(proceedings.getProject())
                .createdAt(proceedings.getCreatedAt())
                .updatedAt(proceedings.getUpdatedAt())
                .deletedAt(null)
                .build();

        proceedingsRepository.save(updatedProceedings);
        return proceedings;
    }
}
