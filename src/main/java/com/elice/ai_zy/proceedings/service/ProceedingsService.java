package com.elice.ai_zy.proceedings.service;

import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.proceedings.dto.CreateProceedingsDTO;
import com.elice.ai_zy.proceedings.dto.UpdateProceedingsDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.repository.ProjectRepository;
import com.elice.ai_zy.user.entity.User;
import com.elice.ai_zy.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProceedingsService {
    private final ProceedingsRepository proceedingsRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    @Transactional
    public Proceedings createProceedings(CreateProceedingsDTO dto, String projectId) {
        User owner = getCurrentUser();

        if (owner == null) {
            throw new CustomException(ErrorType.UNAUTHORIZED);
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new CustomException(ErrorType.PROJECT_NOT_FOUND));

        Proceedings proceedings = Proceedings.builder()
                .title(dto.getTitle())
                .contents(dto.getContents())
                .tags(dto.getTags())
                .attendeeNames(dto.getAttendees())
                .ownerUser(owner)
                .project(project)
                .createdAt(LocalDateTime.now())
                .build();

        return proceedingsRepository.save(proceedings);
    }

    private User getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (principal instanceof Jwt jwt) {
            String userId = jwt.getClaim("sub");

            return userRepository.findByAuth0Id(userId)
                    .orElseThrow(() -> new CustomException(ErrorType.USER_NOT_FOUND));
        }

        throw new CustomException(ErrorType.UNAUTHORIZED);
    }

    @Transactional
    public Proceedings readProceedingById(String projectId, String proceedingsId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new CustomException(ErrorType.PROJECT_NOT_FOUND));

        return proceedingsRepository.findById(proceedingsId)
                .filter(proceedings -> proceedings.getProject().equals(project))
                .orElseThrow(() -> new CustomException(ErrorType.PROCEEDINGS_NOT_FOUND));
    }

    @Transactional
    public List<Proceedings> readAllProceedings(String projectId) {
        projectRepository.findById(projectId)
                .orElseThrow(() -> new CustomException(ErrorType.PROJECT_NOT_FOUND));

        return proceedingsRepository.findByProjectId(projectId);
    }

    @Transactional
    public Proceedings updateProceeding(String proceedingId, UpdateProceedingsDTO dto, String projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new CustomException(ErrorType.PROJECT_NOT_FOUND));

        Proceedings proceedings = proceedingsRepository.findById(proceedingId)
                .orElseThrow(() -> new CustomException(ErrorType.PROCEEDINGS_NOT_FOUND));

        if (!proceedings.getProject().getId().equals(projectId)) {
            throw new CustomException(ErrorType.FORBIDDEN);
        }

        User ownerUser = getCurrentUser();

        proceedings = Proceedings.builder()
                .proceedingsId(proceedings.getProceedingsId())
                .title(dto.getTitle() != null ? dto.getTitle() : proceedings.getTitle())
                .contents(dto.getContents() != null ? dto.getContents() : proceedings.getContents())
                .tags(dto.getTags() != null ? dto.getTags() : proceedings.getTags())
                .attendeeNames(dto.getAttendees())
                .project(project)
                .ownerUser(ownerUser)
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
