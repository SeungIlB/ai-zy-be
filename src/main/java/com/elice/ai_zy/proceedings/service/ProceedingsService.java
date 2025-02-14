package com.elice.ai_zy.proceedings.service;

import com.elice.ai_zy.proceedings.dto.CreateProceedingsDTO;
import com.elice.ai_zy.proceedings.dto.UpdateProceedingsDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.repository.ProjectRepository;
import com.elice.ai_zy.user.entity.User;
import com.elice.ai_zy.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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
            throw new IllegalArgumentException("Owner is required");
        }
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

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

        if (principal instanceof Jwt) {
            Jwt jwt = (Jwt) principal;
            String userId = jwt.getClaim("sub");

            return userRepository.findByAuth0Id(userId)
                    .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        }

        return null;
    }


    @Transactional
    public Proceedings readProceedingById(String projectId, String proceedingsId) {
        System.out.println("Project ID: " + projectId);  // 로그 추가
        // 프로젝트가 존재하는지 확인
        Optional<Project> project = projectRepository.findById(projectId);
        if (project.isEmpty()) {
            throw new IllegalArgumentException("Project not found");
        }

        // 해당 프로젝트에 속한 회의록 조회
        List<Proceedings> proceedingsList = proceedingsRepository.findByProjectId(projectId);

        // proceedingsId가 일치하는 회의록 찾기
        return proceedingsList.stream()
                .filter(proceedings -> proceedings.getProceedingsId().equals(proceedingsId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Proceedings not found with id: " + proceedingsId));
    }

    @Transactional
    public List<Proceedings> readAllProceedings(String projectId) {
        Optional<Project> project = projectRepository.findById(projectId);
        if (project.isEmpty()) {
            throw new IllegalArgumentException("Project not found");
        }

        // 해당 프로젝트에 속한 회의록만 조회
        List<Proceedings> proceedingsList = proceedingsRepository.findByProjectId(projectId);

        return proceedingsList.isEmpty() ? List.of() : proceedingsList;
    }

    @Transactional
    public Proceedings updateProceeding(String proceedingId, UpdateProceedingsDTO dto, String projectId) {
        // 프로젝트가 존재하는지 확인
        Optional<Project> project = projectRepository.findById(projectId);
        if (project.isEmpty()) {
            throw new IllegalArgumentException("Project not found");
        }

        // 해당 프로젝트에 속한 회의록 조회
        Proceedings proceedings = proceedingsRepository.findById(proceedingId)
                .orElseThrow(() -> new IllegalArgumentException("Proceeding not found with id: " + proceedingId));

        // 회의록이 해당 프로젝트에 속하는지 확인
        if (!proceedings.getProject().getId().equals(projectId)) {
            throw new IllegalArgumentException("Proceeding does not belong to the provided project");
        }

        // 현재 로그인한 유저 가져오기
        User ownerUser = getCurrentUser();

        // builder 패턴을 사용하여 회의록 업데이트
        proceedings = Proceedings.builder()
                .proceedingsId(proceedings.getProceedingsId()) // 기존 회의록 ID 유지
                .title(dto.getTitle() != null ? dto.getTitle() : proceedings.getTitle())
                .contents(dto.getContents() != null ? dto.getContents() : proceedings.getContents())
                .tags(dto.getTags() != null ? dto.getTags() : proceedings.getTags())
                .attendeeNames(dto.getAttendees())
                .project(project.get()) // 현재 프로젝트 객체 설정
                .ownerUser(ownerUser) // 현재 로그인한 유저 설정
                .createdAt(proceedings.getCreatedAt()) // 기존 생성일 유지
                .updatedAt(LocalDateTime.now()) // 수정일 업데이트
                .build();

        // 수정된 회의록 저장
        return proceedingsRepository.save(proceedings);
    }

    @Transactional
    public String deleteProceeding(String proceedingId,String projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        Proceedings proceedings = proceedingsRepository.findById(proceedingId)
                .orElseThrow(() -> new EntityNotFoundException("Proceeding not found with id: " + proceedingId));

        proceedingsRepository.delete(proceedings);
        return proceedingId;
    }
}
