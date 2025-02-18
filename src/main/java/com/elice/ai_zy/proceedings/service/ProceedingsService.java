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

import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
public class ProceedingsService {
    private final ProceedingsRepository proceedingsRepository;
    private final ProjectRepository projectRepository;
    private final UserService userService;


    @Transactional
    public Proceedings createProceedings(CreateProceedingsDTO dto, String projectId, Jwt jwt) {
        User owner = userService.findUserByAuth0Id(jwt.getSubject());
        String username = owner.getName();

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new CustomException(ErrorType.PROJECT_NOT_FOUND));

        Proceedings proceedings = Proceedings.builder()
                .title(dto.getTitle())
                .contents(dto.getContents())
                .tags(dto.getTags())
                .owner(username)
                .attendeeNames(dto.getAttendees())
                .project(project)
                .createdAt(LocalDateTime.now())
                .build();

        return proceedingsRepository.save(proceedings);
    }

    @Transactional(readOnly = true)
    public Proceedings readProceedingById(String projectId, String proceedingsId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new CustomException(ErrorType.PROJECT_NOT_FOUND));

        return proceedingsRepository.findById(proceedingsId)
                .filter(proceedings -> proceedings.getProject().equals(project))
                .orElseThrow(() -> new CustomException(ErrorType.PROCEEDINGS_NOT_FOUND));
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public Page<Proceedings> readAllProceedings(String projectId, int page) {
        projectRepository.findById(projectId)
                .orElseThrow(() -> new CustomException(ErrorType.PROJECT_NOT_FOUND));

        PageRequest pageRequest = PageRequest.of(page, 7, Sort.by(Sort.Direction.ASC, "createdAt"));

        return proceedingsRepository.findByProjectId(projectId, pageRequest);
    }


    @Transactional
    public Proceedings updateProceeding(String proceedingId, UpdateProceedingsDTO dto, String projectId, Jwt jwt) {
        User owner = userService.findUserByAuth0Id(jwt.getSubject());
        String username = owner.getName();

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new CustomException(ErrorType.PROJECT_NOT_FOUND));

        Proceedings proceedings = proceedingsRepository.findById(proceedingId)
                .orElseThrow(() -> new CustomException(ErrorType.PROCEEDINGS_NOT_FOUND));

        if (!proceedings.getProject().getId().equals(projectId)) {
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

        return proceedingsRepository.save(proceedings);
    }

    @Transactional
    public String deleteProceeding(String proceedingId, String projectId) {
        projectRepository.findById(projectId)
                .orElseThrow(() -> new CustomException(ErrorType.PROJECT_NOT_FOUND));

        Proceedings proceedings = proceedingsRepository.findById(proceedingId)
                .orElseThrow(() -> new CustomException(ErrorType.PROCEEDINGS_NOT_FOUND));

        proceedingsRepository.delete(proceedings);
        return proceedingId;
    }
}
