package com.elice.ai_zy.proceedings.service;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.service.EntityFinderService;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.proceedings.dto.CreateProceedingsDTO;
import com.elice.ai_zy.proceedings.dto.UpdateProceedingsDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.user.entity.UserRole;
import com.elice.ai_zy.user.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class ProceedingsService {
    private final ProceedingsRepository proceedingsRepository;
    private final EntityFinderService entityFinderService;
    private final UserRoleRepository userRoleRepository;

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
    public Page<Proceedings> readAllProceedings(String projectId, int page, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        log.info("전체 Proceedings 조회 요청: projectId={}, page={}, username={}", projectId, page, owner);
        entityFinderService.findProjectById(projectId);
        PageRequest pageRequest = PageRequest.of(page, 7, Sort.by(Sort.Direction.ASC, "createdAt"));
        Page<Proceedings> proceedingsPage = proceedingsRepository.findByProjectId(projectId, pageRequest);
        log.info("조회된 Proceedings 개수: {}", proceedingsPage.getNumberOfElements());
        return proceedingsPage;
    }

    @Transactional
    public Proceedings updateProceeding(String proceedingId, UpdateProceedingsDTO dto, String projectId, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        List<UserRole> userRoles = userRoleRepository.findByAuth0Id(owner.getId());
        Project project = entityFinderService.findProjectById(projectId);
        Proceedings proceedings = entityFinderService.findProceedingsById(proceedingId);

        boolean hasPermission = userRoles.stream()
                .anyMatch(role -> role.getProject() != null && role.getProject().getId().equals(projectId)); // null 체크 추가

        if (!hasPermission) {
            log.warn("수정 권한 없음: proceedingId={}, 요청한 projectId={}, 실제 projectId={}", proceedingId, projectId, proceedings.getProject().getId());
            throw new CustomException(ErrorType.UNAUTHORIZED);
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
    public String deleteProceeding(String proceedingId, String projectId, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        Project project = entityFinderService.findProjectById(projectId);
        Proceedings proceedings = entityFinderService.findProceedingsById(proceedingId);

        entityFinderService.alreadyDeleted(proceedings);

        log.info("Proceedings 삭제: projectId={}, proceedingsId={}, username={}", projectId, proceedingId, owner);

        // 소프트 삭제 처리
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
                .deletedAt(LocalDateTime.now()) // 소프트 삭제
                .build();

        proceedingsRepository.save(updatedProceedings);

        // 자동 하드 삭제
        autoHardDeleteProceeding(proceedingId, projectId, jwt);

        return proceedingId; // 삭제 후 ID 반환
    }

    @Transactional
    public void autoHardDeleteProceeding(String proceedingId, String projectId, Jwt jwt) {
        Proceedings proceedings = entityFinderService.findProceedingsById(proceedingId);

        // 삭제된 지 7일이 지났는지 확인
        if (proceedings.getDeletedAt() != null) {
            long daysSinceDeleted = Duration.between(proceedings.getDeletedAt(), LocalDateTime.now()).toDays();
            if (daysSinceDeleted >= 7) {
                // 하드 삭제 수행
                log.info("Proceedings 하드 삭제 자동 수행: projectId={}, proceedingsId={}", projectId, proceedingId);
                proceedingsRepository.delete(proceedings);
            }
        }
    }

    @Transactional
    public Proceedings restoreProceedings(String proceedingId, String projectId, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        Project project = entityFinderService.findProjectById(projectId);
        Proceedings proceedings = entityFinderService.findProceedingsById(proceedingId);
        entityFinderService.alreadyDeleted(proceedings);

        // 복구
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
