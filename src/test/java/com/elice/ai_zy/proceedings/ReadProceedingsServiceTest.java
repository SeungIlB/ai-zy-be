package com.elice.ai_zy.proceedings;

import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.global.service.EntityFinderService;
import com.elice.ai_zy.proceedings.dto.CreateProceedingsDTO;
import com.elice.ai_zy.proceedings.dto.ProceedingsResponseDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
import com.elice.ai_zy.proceedings.service.impl.ReadProceedingsServiceImpl;
import com.elice.ai_zy.projects.entity.Project;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static com.elice.ai_zy.global.tag.GlobalTag.개발;
import static com.elice.ai_zy.global.tag.GlobalTag.일반;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;
@ExtendWith(MockitoExtension.class)
public class ReadProceedingsServiceTest {

        @InjectMocks
        private ReadProceedingsServiceImpl readProceedingsService;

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
    void testReadProceedingById_success() {
        String proceedingId = UUID.randomUUID().toString();
        String projectId = mockProject.getId();

        Proceedings proceedings = Proceedings.builder()
                .proceedingsId(proceedingId)
                .title("테스트 회의록")
                .contents("테스트 회의록 내용")
                .project(mockProject)
                .build();

        when(entityFinderService.findProjectById(projectId)).thenReturn(mockProject);
        when(entityFinderService.findProceedingsById(proceedingId)).thenReturn(proceedings);

        Proceedings result = readProceedingsService.readProceedingById(projectId, proceedingId, mockJwt);

        assertEquals(proceedingId, result.getProceedingsId());
        assertEquals("테스트 회의록", result.getTitle());
        verify(entityFinderService, times(1)).findProjectById(projectId);
        verify(entityFinderService, times(1)).findProceedingsById(proceedingId);
    }
    @Test
    void testReadProceedingById_projectNotFound() {
        String proceedingId = UUID.randomUUID().toString();
        String projectId = UUID.randomUUID().toString();

        when(entityFinderService.findProjectById(projectId))
                .thenThrow(new CustomException(ErrorType.PROJECT_NOT_FOUND));

        CustomException exception = assertThrows(CustomException.class, () -> {
            readProceedingsService.readProceedingById(projectId, proceedingId, mockJwt);
        });

        assertEquals(ErrorType.PROJECT_NOT_FOUND.getMessage(), exception.getMessage());
        verify(entityFinderService, times(1)).findProjectById(projectId);
        verify(entityFinderService, never()).findProceedingsById(anyString()); // 실행되지 않아야 함
    }
    @Test
    void testReadProceedingById_proceedingsNotFound() {
        String proceedingId = UUID.randomUUID().toString();
        String projectId = mockProject.getId();

        when(entityFinderService.findProjectById(projectId)).thenReturn(mockProject);
        when(entityFinderService.findProceedingsById(proceedingId))
                .thenThrow(new CustomException(ErrorType.PROCEEDINGS_NOT_FOUND));

        CustomException exception = assertThrows(CustomException.class, () -> {
            readProceedingsService.readProceedingById(projectId, proceedingId, mockJwt);
        });

        assertEquals(ErrorType.PROCEEDINGS_NOT_FOUND.getMessage(), exception.getMessage());
        verify(entityFinderService, times(1)).findProjectById(projectId);
        verify(entityFinderService, times(1)).findProceedingsById(proceedingId);
    }
    @Test
    void testReadAllProceedings_success() {
        String projectId = mockProject.getId();
        int page = 0;

        List<Proceedings> proceedingsList = List.of(
                Proceedings.builder().proceedingsId(UUID.randomUUID().toString()).title("회의1").project(mockProject).build(),
                Proceedings.builder().proceedingsId(UUID.randomUUID().toString()).title("회의2").project(mockProject).build()
        );

        Page<Proceedings> proceedingsPage = new PageImpl<>(proceedingsList);

        when(entityFinderService.findProjectById(projectId)).thenReturn(mockProject);
        when(proceedingsRepository.findByProjectIdAndDeletedAtIsNull(eq(projectId), any(PageRequest.class)))
                .thenReturn(proceedingsPage);

        ProceedingsResponseDTO response = readProceedingsService.readAllProceedings(projectId, page, mockJwt);

        assertEquals(2, response.getContent().size());
        assertEquals("회의1", response.getContent().get(0).getTitle());
        assertEquals("회의2", response.getContent().get(1).getTitle());

        verify(entityFinderService, times(1)).findProjectById(projectId);
        verify(proceedingsRepository, times(1)).findByProjectIdAndDeletedAtIsNull(eq(projectId), any(PageRequest.class));
    }
    @Test
    void testReadAllProceedings_projectNotFound() {
        String projectId = UUID.randomUUID().toString();
        int page = 0;

        when(entityFinderService.findProjectById(projectId))
                .thenThrow(new CustomException(ErrorType.PROJECT_NOT_FOUND));

        CustomException exception = assertThrows(CustomException.class, () -> {
            readProceedingsService.readAllProceedings(projectId, page, mockJwt);
        });

        assertEquals(ErrorType.PROJECT_NOT_FOUND.getMessage(), exception.getMessage());

        verify(entityFinderService, times(1)).findProjectById(projectId);
        verify(proceedingsRepository, never()).findByProjectIdAndDeletedAtIsNull(eq(projectId), any(PageRequest.class));
    }

    @Test
    void testReadAllProceedings_proceedingsNotFound() {
        String projectId = mockProject.getId();
        int page = 0;

        when(entityFinderService.findProjectById(projectId)).thenReturn(mockProject);

        when(proceedingsRepository.findByProjectIdAndDeletedAtIsNull(eq(projectId), any(PageRequest.class)))
                .thenReturn(Page.empty());

        ProceedingsResponseDTO response = readProceedingsService.readAllProceedings(projectId, page, mockJwt);

        assertEquals(0, response.getContent().size());

        verify(entityFinderService, times(1)).findProjectById(projectId);
        verify(proceedingsRepository, times(1)).findByProjectIdAndDeletedAtIsNull(eq(projectId), any(PageRequest.class));
    }

}
