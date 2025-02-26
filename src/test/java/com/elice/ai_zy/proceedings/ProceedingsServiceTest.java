//package com.elice.ai_zy.proceedings;
//
//import static com.elice.ai_zy.proceedings.dto.ProceedingsTags.일반;
//import static com.elice.ai_zy.projects.entity.ProjectTag.개발;
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//import com.auth0.json.mgmt.users.User;
//import com.elice.ai_zy.global.exception.CustomException;
//import com.elice.ai_zy.global.service.EntityFinderService;
//import com.elice.ai_zy.global.exception.ErrorType;
//import com.elice.ai_zy.proceedings.dto.CreateProceedingsDTO;
//import com.elice.ai_zy.proceedings.entity.Proceedings;
//import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
//import com.elice.ai_zy.proceedings.service.ProceedingsService;
//import com.elice.ai_zy.projects.entity.Project;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.security.oauth2.jwt.Jwt;
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.UUID;
//
//@ExtendWith(MockitoExtension.class)
//class ProceedingsServiceTest {
//
//    @Mock
//    private ProceedingsRepository proceedingsRepository;
//
//    @Mock
//    private EntityFinderService entityFinderService;
//
//    @InjectMocks
//    private ProceedingsService proceedingsService;
//
//    private Project project;
//    private Proceedings proceedings;
//    private User user;
//    private Jwt jwt;
//
//    @BeforeEach
//    void setUp() {
//        project = new Project();
//        project.setId("1");
//        project.setTitle("Test Project");
//        project.setDescription("Test Description");
//        project.setTag(개발);
//
//        proceedings = Proceedings.builder()
//                .proceedingsId("101")
//                .title("Test Proceedings")
//                .contents("Test Contents")
//                .tags(일반)
//                .owner("user1")
//                .attendeeNames(List.of("user1", "user2"))
//                .project(project)
//                .createdAt(LocalDateTime.now())
//                .build();
//
//        user = mock(User.class);
//        jwt = mock(Jwt.class);
//    }
//
//    @Test
//    void createProceedings_Success() {
//        CreateProceedingsDTO dto = new CreateProceedingsDTO(
//                "New Meeting", "Details", 일반, "testUser", List.of("user1", "user2"), LocalDateTime.now()
//        );
//
//        lenient().when(jwt.getSubject()).thenReturn("auth0|123");
//        lenient().when(entityFinderService.findUserByJwt(jwt)).thenReturn(user);
//        lenient().when(user.getName()).thenReturn("testUser");
//        lenient().when(entityFinderService.findProjectById("1")).thenReturn(project);
//
//        lenient().when(proceedingsRepository.save(any(Proceedings.class)))
//                .thenAnswer(invocation -> {
//                    Proceedings proceedings = invocation.getArgument(0);
//                    return Proceedings.builder()
//                            .proceedingsId(UUID.randomUUID().toString())
//                            .title(proceedings.getTitle())  // 🔹 title 설정 확인
//                            .contents(proceedings.getContents())
//                            .tags(proceedings.getTags())
//                            .project(proceedings.getProject())
//                            .owner(proceedings.getOwner())
//                            .attendeeNames(proceedings.getAttendeeNames())
//                            .createdAt(proceedings.getCreatedAt())
//                            .build();
//                });
//
//        Proceedings result = proceedingsService.createProceedings(dto, "1", jwt);
//
//        assertNotNull(result);
//        assertEquals("New Meeting", result.getTitle());
//        assertNotNull(result.getProceedingsId());
//        verify(proceedingsRepository).save(any(Proceedings.class));
//    }
//
//    @Test
//    void readProceedingById_NotFound() {
//        when(entityFinderService.findProjectById("1")).thenReturn(project);
//        when(entityFinderService.findProceedingsById("101")).thenThrow(new CustomException(ErrorType.PROCEEDINGS_NOT_FOUND));
//
//        assertThrows(CustomException.class, () -> proceedingsService.readProceedingById("1", "101", jwt));
//    }
//
//    @Test
//    void deleteProceeding_Success() {
//        when(entityFinderService.findProjectById("1")).thenReturn(project);
//        when(entityFinderService.findProceedingsById("101")).thenReturn(proceedings);
//        doNothing().when(proceedingsRepository).delete(proceedings);
//
//        String result = proceedingsService.deleteProceeding("101", "1", jwt);
//        assertEquals("101", result);
//        verify(proceedingsRepository).delete(proceedings);
//    }
//
//    @Test
//    void createProceedings_Fail_ProjectIdNull() {
//        CreateProceedingsDTO dto = new CreateProceedingsDTO("New Meeting", "Details", 일반, "testUser", List.of("user1", "user2"), LocalDateTime.now());
//
//        lenient().when(jwt.getSubject()).thenReturn("auth0|123");
//
//        User mockUser = mock(User.class);
//        lenient().when(entityFinderService.findUserByJwt(jwt)).thenReturn(mockUser);
//        lenient().when(mockUser.getName()).thenReturn("testUser");
//
//        when(entityFinderService.findProjectById(null)).thenThrow(new CustomException(ErrorType.NULL_POINT_EXCEPTION));
//
//        CustomException exception = assertThrows(CustomException.class, () ->
//                proceedingsService.createProceedings(dto, null, jwt)
//        );
//
//        assertEquals(ErrorType.NULL_POINT_EXCEPTION, exception.getErrorType());
//    }
//
//    @Test
//    void createProceedings_Fail_UserNotFound() {
//        CreateProceedingsDTO dto = new CreateProceedingsDTO("New Meeting", "Details", 일반, null, List.of("user1", "user2"), LocalDateTime.now());
//
//        lenient().when(jwt.getSubject()).thenReturn("auth0|123");
//        lenient().when(entityFinderService.findUserByJwt(jwt)).thenThrow(new CustomException(ErrorType.NULL_POINT_EXCEPTION));
//
//        Exception exception = assertThrows(CustomException.class, () ->
//                proceedingsService.createProceedings(dto, "1", jwt)
//        );
//
//        assertEquals(ErrorType.NULL_POINT_EXCEPTION, ((CustomException) exception).getErrorType());
//    }
//}
