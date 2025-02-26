//package com.elice.ai_zy.proceedings;
//
//import com.elice.ai_zy.global.service.EntityFinderService;
//import com.elice.ai_zy.proceedings.dto.UpdateProceedingsDTO;
//import com.elice.ai_zy.proceedings.entity.Proceedings;
//import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
//import com.elice.ai_zy.proceedings.service.impl.CreateAndUpdateProceedingsServiceImpl;
//import com.elice.ai_zy.projects.entity.Project;
//import com.elice.ai_zy.user.entity.UserRole;
//import com.elice.ai_zy.user.repository.UserRoleRepository;
//import com.elice.ai_zy.global.exception.CustomException;
//import com.elice.ai_zy.global.exception.ErrorType;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//import org.springframework.security.oauth2.jwt.Jwt;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.UUID;
//
//import static com.elice.ai_zy.global.tag.GlobalTag.개발;
//import static com.elice.ai_zy.global.tag.GlobalTag.일반;
//import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.*;
//
//public class UpdateProceedingsServiceTest {
//
//    @InjectMocks
//    private CreateAndUpdateProceedingsServiceImpl createProceedingsService;
//
//    @Mock
//    private ProceedingsRepository proceedingsRepository;
//
//    @Mock
//    private EntityFinderService entityFinderService;
//
//    @Mock
//    private UserRoleRepository userRoleRepository;
//
//    private UpdateProceedingsDTO validDto;
//    private Project mockProject;
//    private Jwt mockJwt;
//    private Proceedings mockProceedings;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//
//        validDto = UpdateProceedingsDTO.builder()
//                .title("회의 제목 수정")
//                .contents("회의 내용 수정")
//                .tags(일반)
//                .attendees(List.of("김민수", "박수빈"))
//                .build();
//
//        mockProject = new Project();
//        mockProject.setId(UUID.randomUUID().toString());
//        mockProject.setTitle("테스트 프로젝트");
//        mockProject.setDescription("테스트 프로젝트 설명");
//        mockProject.setTag(개발);
//
//        mockJwt = mock(Jwt.class);
//        when(mockJwt.getSubject()).thenReturn("auth0|testUserId");
//
//        mockProceedings = Proceedings.builder()
//                .proceedingsId(UUID.randomUUID().toString())
//                .title("기존 회의 제목")
//                .contents("기존 회의 내용")
//                .tags(일반)
//                .attendeeNames(List.of("김민수", "박수빈"))
//                .project(mockProject)
//                .createdAt(LocalDateTime.now())
//                .updatedAt(LocalDateTime.now())
//                .build();
//
//        when(entityFinderService.findProjectById(anyString())).thenReturn(mockProject);
//        when(entityFinderService.findProceedingsById(anyString())).thenReturn(mockProceedings);
//    }
//
//    @Test
//    void updateProceeding_성공_테스트() {
//        // given
//        String proceedingId = mockProceedings.getProceedingsId();
//        String projectId = mockProject.getId();
//        UpdateProceedingsDTO updateDto = UpdateProceedingsDTO.builder()
//                .title("새로운 회의 제목")
//                .contents("회의 내용 수정")
//                .tags(일반)
//                .attendees(List.of("김민수", "박수빈"))
//                .updatedAt(LocalDateTime.now())  // 추가된 필드 (예: 수정된 시간)
//                .build();
//
//        // Mocking
//        when(userRoleRepository.findByAuth0Id(mockJwt.getSubject())).thenReturn(List.of(new UserRole()));
//
//        // when
//        Proceedings updatedProceedings = createProceedingsService.updateProceeding(proceedingId, updateDto, projectId, mockJwt);
//
//        // then
//        assertThat(updatedProceedings).isNotNull();
//        assertThat(updatedProceedings.getTitle()).isEqualTo(updateDto.getTitle());
//        assertThat(updatedProceedings.getContents()).isEqualTo(updateDto.getContents());
//        assertThat(updatedProceedings.getTags()).isEqualTo(updateDto.getTags());
//        assertThat(updatedProceedings.getAttendeeNames()).isEqualTo(updateDto.getAttendees());
//
//        // verify interaction
//        verify(entityFinderService, times(1)).findUserByJwt(mockJwt);
//        verify(entityFinderService, times(1)).findProjectById(projectId);
//        verify(entityFinderService, times(1)).findProceedingsById(proceedingId);
//        verify(userRoleRepository, times(1)).findByAuth0Id(mockJwt.getSubject());
//        verify(proceedingsRepository, times(1)).save(updatedProceedings);
//    }
//
//    @Test
//    void updateProceeding_권한없음_예외발생() {
//        // given
//        String proceedingId = mockProceedings.getProceedingsId();
//        String projectId = mockProject.getId();
//        UpdateProceedingsDTO updateDto = UpdateProceedingsDTO.builder()
//                .title("새로운 회의 제목")
//                .contents("회의 내용 수정")
//                .tags(일반)
//                .attendees(List.of("김민수", "박수빈"))
//                .updatedAt(LocalDateTime.now())  // 추가된 필드 (예: 수정된 시간)
//                .build();
//
//        // Simulate no permission scenario
//        when(userRoleRepository.findByAuth0Id(mockJwt.getSubject())).thenReturn(List.of()); // no roles in the project
//
//        // when & then
//        CustomException exception = assertThrows(CustomException.class,
//                () -> createProceedingsService.updateProceeding(proceedingId, updateDto, projectId, mockJwt));
//
//        assertThat(exception.getErrorType()).isEqualTo(ErrorType.UNAUTHORIZED);
//
//        // verify interaction
//        verify(entityFinderService, times(1)).findUserByJwt(mockJwt);
//        verify(entityFinderService, times(1)).findProjectById(projectId);
//        verify(entityFinderService, times(1)).findProceedingsById(proceedingId);
//        verify(userRoleRepository, times(1)).findByAuth0Id(mockJwt.getSubject());
//    }
//}
