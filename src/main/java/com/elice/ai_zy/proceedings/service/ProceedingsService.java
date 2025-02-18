package com.elice.ai_zy.proceedings.service;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.proceedings.dto.CreateProceedingsDTO;
import com.elice.ai_zy.proceedings.dto.UpdateProceedingsDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.repository.ProjectRepository;
import com.elice.ai_zy.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProceedingsService {
    private final ProceedingsRepository proceedingsRepository;
    private final ProjectRepository projectRepository;
    private final UserService userService;

    @Transactional
    public Proceedings createProceedings(CreateProceedingsDTO dto, String projectId, Jwt jwt) {
        User owner = userService.findUserByAuth0Id(jwt.getSubject());
        if (owner == null) {
            log.error("유저 정보를 찾을 수 없음: auth0Id={}", jwt.getSubject());
            throw new CustomException(ErrorType.UNAUTHORIZED); // CustomException 던지기
        }

        String username = owner.getName();

        if(projectId == null){
            log.error("프로젝트 정보를 찾을 수 없음: projectId={}", projectId);
            throw new CustomException(ErrorType.PROJECT_NOT_FOUND);
        }

        log.info("Proceedings 생성 요청: projectId={}, username={}", projectId, username);

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> {
                    log.error("프로젝트를 찾을 수 없음: projectId={}", projectId);
                    return new CustomException(ErrorType.PROJECT_NOT_FOUND);
                });

        Proceedings proceedings = Proceedings.builder()
                .title(dto.getTitle())
                .contents(dto.getContents())
                .tags(dto.getTags())
                .owner(username)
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

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> {
                    log.error("프로젝트를 찾을 수 없음: projectId={}", projectId);
                    return new CustomException(ErrorType.PROJECT_NOT_FOUND);
                });

        return proceedingsRepository.findById(proceedingsId)
                .filter(proceedings -> {
                    boolean isSameProject = proceedings.getProject().equals(project);
                    if (!isSameProject) {
                        log.warn("해당 프로젝트의 회의록이 아님: proceedingsId={}, projectId={}", proceedingsId, projectId);
                    }
                    return isSameProject;
                })
                .orElseThrow(() -> {
                    log.error("회의록을 찾을 수 없음: proceedingsId={}", proceedingsId);
                    return new CustomException(ErrorType.PROCEEDINGS_NOT_FOUND);
                });
    }

    @Transactional(readOnly = true)
    public Page<Proceedings> readAllProceedings(String projectId, int page) {
        log.info("전체 Proceedings 조회 요청: projectId={}, page={}", projectId, page);

        projectRepository.findById(projectId)
                .orElseThrow(() -> {
                    log.error("프로젝트를 찾을 수 없음: projectId={}", projectId);
                    return new CustomException(ErrorType.PROJECT_NOT_FOUND);
                });

        PageRequest pageRequest = PageRequest.of(page, 7, Sort.by(Sort.Direction.ASC, "createdAt"));
        Page<Proceedings> proceedingsPage = proceedingsRepository.findByProjectId(projectId, pageRequest);

        log.info("조회된 Proceedings 개수: {}", proceedingsPage.getNumberOfElements());
        return proceedingsPage;
    }

    @Transactional
    public Proceedings updateProceeding(String proceedingId, UpdateProceedingsDTO dto, String projectId, Jwt jwt) {
        User owner = userService.findUserByAuth0Id(jwt.getSubject());
        if (owner == null) {
            log.error("유저 정보를 찾을 수 없음: auth0Id={}", jwt.getSubject());
            throw new CustomException(ErrorType.UNAUTHORIZED); // CustomException 던지기
        }

        String username = owner.getName();

        if(projectId == null){
            log.error("프로젝트 정보를 찾을 수 없음: projectId={}", projectId);
            throw new CustomException(ErrorType.PROJECT_NOT_FOUND);
        }

        log.info("Proceedings 수정 요청: proceedingId={}, projectId={}, username={}", proceedingId, projectId, username);

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> {
                    log.error("프로젝트를 찾을 수 없음: projectId={}", projectId);
                    return new CustomException(ErrorType.PROJECT_NOT_FOUND);
                });

        Proceedings proceedings = proceedingsRepository.findById(proceedingId)
                .orElseThrow(() -> {
                    log.error("회의록을 찾을 수 없음: proceedingId={}", proceedingId);
                    return new CustomException(ErrorType.PROCEEDINGS_NOT_FOUND);
                });

        if (!proceedings.getProject().getId().equals(projectId)) {
            log.warn("수정 권한 없음: proceedingId={}, 요청한 projectId={}, 실제 projectId={}", proceedingId, projectId, proceedings.getProject().getId());
            throw new CustomException(ErrorType.FORBIDDEN);
        }

        proceedings = Proceedings.builder()
                .proceedingsId(proceedings.getProceedingsId())
                .title(dto.getTitle() != null ? dto.getTitle() : proceedings.getTitle())
                .contents(dto.getContents() != null ? dto.getContents() : proceedings.getContents())
                .tags(dto.getTags() != null ? dto.getTags() : proceedings.getTags())
                .attendeeNames(dto.getAttendees())
                .owner(username)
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
        log.info("Proceedings 삭제 요청: proceedingId={}, projectId={}", proceedingId, projectId);

        projectRepository.findById(projectId)
                .orElseThrow(() -> {
                    log.error("프로젝트를 찾을 수 없음: projectId={}", projectId);
                    return new CustomException(ErrorType.PROJECT_NOT_FOUND);
                });

        Proceedings proceedings = proceedingsRepository.findById(proceedingId)
                .orElseThrow(() -> {
                    log.error("회의록을 찾을 수 없음: proceedingId={}", proceedingId);
                    return new CustomException(ErrorType.PROCEEDINGS_NOT_FOUND);
                });

        proceedingsRepository.delete(proceedings);
        log.info("Proceedings 삭제 완료: proceedingId={}", proceedingId);

        return proceedingId;
    }

}