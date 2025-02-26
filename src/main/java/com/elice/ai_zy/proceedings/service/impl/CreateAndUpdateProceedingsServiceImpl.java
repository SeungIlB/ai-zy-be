package com.elice.ai_zy.proceedings.service.impl;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.global.service.EntityFinderService;
import com.elice.ai_zy.proceedings.dto.CreateProceedingsDTO;
import com.elice.ai_zy.proceedings.dto.UpdateProceedingsDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
import com.elice.ai_zy.proceedings.service.CreateAndUpdateProceedingsService;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.user.entity.UserRole;
import com.elice.ai_zy.user.repository.UserRoleRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreateAndUpdateProceedingsServiceImpl implements CreateAndUpdateProceedingsService {

    private final ProceedingsRepository proceedingsRepository;
    private final EntityFinderService entityFinderService;
    private final UserRoleRepository userRoleRepository;

    @Transactional
    public Proceedings createProceedings(CreateProceedingsDTO dto, String projectId, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        Project project = entityFinderService.findProjectById(projectId);
        entityFinderService.validateProceedingsDto(dto);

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

        // attendeeNames 값 업데이트 여부 체크 (변경이 없다면 기존 값 그대로 사용)
        List<String> updatedAttendees = dto.getAttendees() != null && !dto.getAttendees().isEmpty()
                ? dto.getAttendees() : proceedings.getAttendeeNames();

        proceedings = Proceedings.builder()
                .proceedingsId(proceedings.getProceedingsId())
                .title(dto.getTitle() != null ? dto.getTitle() : proceedings.getTitle())
                .contents(dto.getContents() != null ? dto.getContents() : proceedings.getContents())
                .tags(dto.getTags() != null ? dto.getTags() : proceedings.getTags())
                .attendeeNames(updatedAttendees)
                .owner(owner.getName())
                .project(project)
                .createdAt(proceedings.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        Proceedings updatedProceedings = proceedingsRepository.save(proceedings);
        log.info("Proceedings 수정 완료: proceedingsId={}", updatedProceedings.getProceedingsId());
        return updatedProceedings;
    }
}
