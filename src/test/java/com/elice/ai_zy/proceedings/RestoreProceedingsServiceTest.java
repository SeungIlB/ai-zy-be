package com.elice.ai_zy.proceedings;

import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.global.service.EntityFinderService;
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
import java.util.UUID;

import static com.elice.ai_zy.global.tag.GlobalTag.일반;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class RestoreProceedingsServiceTest {

    @Mock
    private EntityFinderService entityFinderService;

    @Mock
    private ProceedingsRepository proceedingsRepository;

    @InjectMocks
    private DeleteAndRestoreProceedingsServiceImpl proceedingsService;

    private Project mockProject;
    private Proceedings mockProceeding;
    private com.auth0.json.mgmt.users.User mockUser;
    private Jwt mockJwt;
    private String proceedingId;
    private String projectId;

    @BeforeEach
    void setUp() {
        mockJwt = mock(Jwt.class);
        mockUser = mock(com.auth0.json.mgmt.users.User.class);
        proceedingId = UUID.randomUUID().toString();
        projectId = UUID.randomUUID().toString();

        mockProject = new Project();
        mockProject.setId(projectId);
        mockProject.setTitle("테스트 프로젝트");

        mockProceeding = Proceedings.builder()
                .proceedingsId(proceedingId)
                .title("테스트 회의록")
                .contents("테스트 회의 내용")
                .tags(일반)
                .owner("김민수")
                .project(mockProject)
                .createdAt(LocalDateTime.now())
                .deletedAt(LocalDateTime.now()) // 삭제된 상태
                .build();

        lenient().when(mockJwt.getSubject()).thenReturn("auth0|testUserId");
        lenient().when(entityFinderService.findUserByJwt(mockJwt)).thenReturn(mockUser);
        lenient().when(entityFinderService.findProjectById(projectId)).thenReturn(mockProject);
        lenient().when(entityFinderService.findProceedingsById(proceedingId)).thenReturn(mockProceeding);
    }

    @Test
    void restoreProceedings_success() {
        Proceedings mockProceeding = Proceedings.builder()
                .proceedingsId(proceedingId)
                .build();

        doNothing().when(entityFinderService).alreadyDeleted(any(Proceedings.class));  // any(Proceedings.class) 사용

        when(proceedingsRepository.save(any(Proceedings.class))).thenReturn(mockProceeding);

        Proceedings restoredProceeding = proceedingsService.restoreProceedings(proceedingId, projectId, mockJwt);

        assertThat(restoredProceeding).isNotNull();
        assertThat(restoredProceeding.getProceedingsId()).isEqualTo(proceedingId);
        assertThat(restoredProceeding.getDeletedAt()).isNull();
        verify(proceedingsRepository, times(1)).save(any(Proceedings.class));
    }



    @Test
    void restoreProceedings_proceedingNotFound() {
        // given
        when(entityFinderService.findProceedingsById(proceedingId)).thenThrow(new CustomException(ErrorType.PROCEEDINGS_NOT_FOUND));

        // when & then
        assertThatThrownBy(() -> proceedingsService.restoreProceedings(proceedingId, projectId, mockJwt))
                .isInstanceOf(CustomException.class)
                .hasMessageContaining(ErrorType.PROCEEDINGS_NOT_FOUND.getMessage());
    }

    @Test
    void restoreProceedings_projectNotFound() {
        // given
        when(entityFinderService.findProjectById(projectId)).thenThrow(new CustomException(ErrorType.PROJECT_NOT_FOUND));

        // when & then
        assertThatThrownBy(() -> proceedingsService.restoreProceedings(proceedingId, projectId, mockJwt))
                .isInstanceOf(CustomException.class)
                .hasMessageContaining(ErrorType.PROJECT_NOT_FOUND.getMessage());
    }

    @Test
    void restoreProceedings_alreadyActive() {
        // given
        mockProceeding = mock(Proceedings.class);
        when(entityFinderService.findProceedingsById(proceedingId)).thenReturn(mockProceeding);
        doThrow(new CustomException(ErrorType.ALREADY_PROCEEDINGS_RESTORED)).when(entityFinderService).alreadyDeleted(mockProceeding);

        // when & then
        assertThatThrownBy(() -> proceedingsService.restoreProceedings(proceedingId, projectId, mockJwt))
                .isInstanceOf(CustomException.class)
                .hasMessageContaining(ErrorType.ALREADY_PROCEEDINGS_RESTORED.getMessage());
    }
}
