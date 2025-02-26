package com.elice.ai_zy.proceedings;

import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.global.service.EntityFinderService;
import com.elice.ai_zy.proceedings.dto.CreateProceedingsDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
import com.elice.ai_zy.proceedings.service.impl.DeleteAndRestoreProceedingsServiceImpl;
import com.elice.ai_zy.projects.entity.Project;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static com.elice.ai_zy.global.tag.GlobalTag.개발;
import static com.elice.ai_zy.global.tag.GlobalTag.일반;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteProceedingsServiceTest {

    @InjectMocks
    private DeleteAndRestoreProceedingsServiceImpl deleteAndRestoreProceedingsService;

    @Mock
    private ProceedingsRepository proceedingsRepository;

    @Mock
    private EntityFinderService entityFinderService;

    private CreateProceedingsDTO validDto;
    private Project mockProject;
    private Jwt mockJwt;

    @BeforeEach
    void setUp() {
        validDto = CreateProceedingsDTO.builder()
                .title("회의 제목")
                .contents("회의 내용이 최소 10자 이상이어야 합니다.")
                .tags(일반)
                .ownerName("김민수")
                .attendees(List.of("김민수", "박수빈"))
                .createdAt(LocalDateTime.now())
                .build();

        mockProject = new Project();
        mockProject.setId(UUID.randomUUID().toString());
        mockProject.setTitle("테스트 프로젝트");
        mockProject.setDescription("테스트 프로젝트 설명");
        mockProject.setTag(개발);

        mockJwt = mock(Jwt.class);
        lenient().when(mockJwt.getSubject()).thenReturn("auth0|testUserId");

        when(entityFinderService.findUserByJwt(mockJwt)).thenReturn(new com.auth0.json.mgmt.users.User());
        lenient().when(entityFinderService.findProjectById(anyString())).thenReturn(mockProject);
        lenient().doNothing().when(entityFinderService).validateProceedingsDto(validDto);
    }

    @Test
    void testDeleteProceeding_projectNotFound() {
        String proceedingId = UUID.randomUUID().toString();
        String projectId = UUID.randomUUID().toString();

        when(entityFinderService.findProjectById(projectId))
                .thenThrow(new CustomException(ErrorType.PROJECT_NOT_FOUND));

        CustomException exception = assertThrows(CustomException.class, () -> {
            deleteAndRestoreProceedingsService.deleteProceeding(proceedingId, projectId, mockJwt);
        });

        assertEquals(ErrorType.PROJECT_NOT_FOUND.getMessage(), exception.getMessage());
        verify(entityFinderService, times(1)).findProjectById(projectId);
        verify(entityFinderService, never()).findProceedingsById(anyString()); // 실행되지 않아야 함
    }

    @Test
    void testDeleteProceeding_proceedingsNotFound() {
        String proceedingId = UUID.randomUUID().toString();
        String projectId = UUID.randomUUID().toString();

        when(entityFinderService.findProjectById(projectId)).thenReturn(mockProject);
        when(entityFinderService.findProceedingsById(proceedingId))
                .thenThrow(new CustomException(ErrorType.PROCEEDINGS_NOT_FOUND));

        CustomException exception = assertThrows(CustomException.class, () -> {
            deleteAndRestoreProceedingsService.deleteProceeding(proceedingId, projectId, mockJwt);
        });

        assertEquals(ErrorType.PROCEEDINGS_NOT_FOUND.getMessage(), exception.getMessage());
        verify(entityFinderService, times(1)).findProjectById(projectId);
        verify(entityFinderService, times(1)).findProceedingsById(proceedingId);
    }

    @Test
    void testDeleteProceeding_success() {
        String proceedingId = UUID.randomUUID().toString();
        String projectId = UUID.randomUUID().toString();

        Proceedings proceedings = Proceedings.builder()
                .proceedingsId(proceedingId)
                .title("테스트 회의록")
                .contents("테스트 회의록 내용")
                .tags(일반)
                .attendeeNames(List.of("김민수", "박수빈"))
                .owner(String.valueOf(new com.auth0.json.mgmt.users.User()))
                .project(mockProject)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(entityFinderService.findProjectById(projectId)).thenReturn(mockProject);
        when(entityFinderService.findProceedingsById(proceedingId)).thenReturn(proceedings);

        String deletedProceedingId = deleteAndRestoreProceedingsService.deleteProceeding(proceedingId, projectId, mockJwt);

        assertEquals(proceedingId, deletedProceedingId);
        verify(proceedingsRepository, times(1)).save(any(Proceedings.class));

        verify(proceedingsRepository).save(argThat(savedProceedings ->
                savedProceedings.getDeletedAt() != null
        ));
    }
}
