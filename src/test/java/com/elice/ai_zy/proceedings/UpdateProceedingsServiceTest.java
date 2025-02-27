package com.elice.ai_zy.proceedings;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.global.service.EntityFinderService;
import com.elice.ai_zy.proceedings.dto.UpdateProceedingsDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
import com.elice.ai_zy.proceedings.service.impl.CreateAndUpdateProceedingsServiceImpl;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static com.elice.ai_zy.global.tag.GlobalTag.개발;
import static com.elice.ai_zy.global.tag.GlobalTag.일반;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UpdateProceedingsServiceTest {
    @InjectMocks
    private CreateAndUpdateProceedingsServiceImpl updateProceedingsService;

    @Mock
    private ProceedingsRepository proceedingsRepository;

    @Mock
    private EntityFinderService entityFinderService;

    @Mock
    private UserService userService;

    private UpdateProceedingsDTO validDto;
    private Project mockProject;
    private Jwt mockJwt;
    private String proceedingId;
    private String projectId;
    private Proceedings mockProceedings;

    @BeforeEach
    void setUp() {
        proceedingId = UUID.randomUUID().toString();
        projectId = UUID.randomUUID().toString();

        validDto = UpdateProceedingsDTO.builder()
                .title("Updated Title")
                .contents("Updated Content")
                .attendees(List.of("attendee1"))
                .tags(일반)
                .build();

        mockProject = new Project();
        mockProject.setId(UUID.randomUUID().toString());
        mockProject.setTitle("테스트 프로젝트");
        mockProject.setDescription("테스트 프로젝트 설명");
        mockProject.setTag(개발);

        // Jwt mock 설정
        mockJwt = mock(Jwt.class);
        lenient().when(mockJwt.getSubject()).thenReturn("auth0|testUserId");

        mockProceedings = Proceedings.builder()
                .proceedingsId(proceedingId)
                .title("Original Title")
                .contents("Original Content")
                .attendeeNames(List.of("attendee1"))
                .tags(개발)
                .project(mockProject)
                .owner("Owner Name")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(entityFinderService.findUserByJwt(mockJwt)).thenReturn(new User());
        lenient().when(entityFinderService.findProjectById(projectId)).thenReturn(mockProject);
        lenient().when(entityFinderService.findProceedingsById(proceedingId)).thenReturn(mockProceedings);
        lenient().doNothing().when(entityFinderService).validateProceedingsDto(validDto);
    }



    @Test
    void updateProceedingTest_Success() {
        when(proceedingsRepository.save(any(Proceedings.class)))
                .thenAnswer(invocation -> {
                    Proceedings savedProceedings = invocation.getArgument(0);
                    return Proceedings.builder()
                            .proceedingsId(savedProceedings.getProceedingsId())
                            .title(validDto.getTitle())
                            .contents(validDto.getContents())
                            .attendeeNames(validDto.getAttendees())
                            .tags(savedProceedings.getTags())
                            .owner(savedProceedings.getOwner())
                            .project(savedProceedings.getProject())
                            .createdAt(savedProceedings.getCreatedAt())
                            .updatedAt(LocalDateTime.now())
                            .build();
                });

        Proceedings updatedProceedings = updateProceedingsService.updateProceeding(proceedingId, validDto, projectId, mockJwt);

        assertThat(updatedProceedings).isNotNull();
        assertThat(updatedProceedings.getTitle()).isEqualTo(validDto.getTitle());
        assertThat(updatedProceedings.getContents()).isEqualTo(validDto.getContents());
        assertThat(updatedProceedings.getAttendeeNames()).isEqualTo(validDto.getAttendees());
        verify(proceedingsRepository, times(1)).save(any(Proceedings.class));
    }


    @Test
    void updateProceedingTest_ProceedingsNotFound() {
        when(entityFinderService.findProceedingsById(proceedingId)).thenThrow(new CustomException(ErrorType.PROCEEDINGS_NOT_FOUND));

        CustomException exception = assertThrows(CustomException.class,
                () -> updateProceedingsService.updateProceeding(proceedingId, validDto, projectId, mockJwt));

        assertThat(exception.getErrorType()).isEqualTo(ErrorType.PROCEEDINGS_NOT_FOUND);
    }

    @Test
    void updateProceedingTest_ProjectNotFound() {
        when(entityFinderService.findProjectById(projectId)).thenThrow(new CustomException(ErrorType.PROJECT_NOT_FOUND));

        CustomException exception = assertThrows(CustomException.class,
                () -> updateProceedingsService.updateProceeding(proceedingId, validDto, projectId, mockJwt));

        assertThat(exception.getErrorType()).isEqualTo(ErrorType.PROJECT_NOT_FOUND);
    }

    @Test
    void updateProceedingTest_Unauthorized() {
        when(entityFinderService.findUserByJwt(mockJwt)).thenThrow(new CustomException(ErrorType.UNAUTHORIZED));

        CustomException exception = assertThrows(CustomException.class,
                () -> updateProceedingsService.updateProceeding(proceedingId, validDto, projectId, mockJwt));

        assertThat(exception.getErrorType()).isEqualTo(ErrorType.UNAUTHORIZED);
    }
}
