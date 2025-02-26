//package com.elice.ai_zy.proceedings;
//
//import com.elice.ai_zy.global.service.EntityFinderService;
//import com.elice.ai_zy.proceedings.dto.CreateProceedingsDTO;
//import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
//import com.elice.ai_zy.proceedings.service.impl.CreateAndUpdateProceedingsServiceImpl;
//import com.elice.ai_zy.projects.entity.Project;
//import com.elice.ai_zy.user.service.UserService;
//import org.junit.jupiter.api.BeforeEach;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.springframework.security.oauth2.jwt.Jwt;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.UUID;
//
//import static com.elice.ai_zy.global.tag.GlobalTag.개발;
//import static com.elice.ai_zy.global.tag.GlobalTag.일반;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.*;
//import static org.mockito.Mockito.lenient;
//
//public class ReadProceedingsServiceTest {
//    @InjectMocks
//    private CreateAndUpdateProceedingsServiceImpl createProceedingsService;
//
//
//    @Mock
//    private ProceedingsRepository proceedingsRepository;
//
//    @Mock
//    private EntityFinderService entityFinderService;
//
//    @Mock
//    private UserService userService;
//
//    private CreateProceedingsDTO validDto;
//    private Project mockProject;
//    private Jwt mockJwt;
//
//    @BeforeEach
//    void setUp() {
//        validDto = CreateProceedingsDTO.builder()
//                .title("회의 제목")
//                .contents("회의 내용이 최소 10자 이상이어야 합니다.")
//                .tags(일반)
//                .ownerName("김민수")
//                .attendees(List.of("김민수", "박수빈"))
//                .createdAt(LocalDateTime.now())
//                .build();
//
//        mockProject = new Project();
//        mockProject.setId(UUID.randomUUID().toString());
//        mockProject.setTitle("테스트 프로젝트");
//        mockProject.setDescription("테스트 프로젝트 설명");
//        mockProject.setTag(개발);
//
//        mockJwt = mock(Jwt.class);
//        lenient().when(mockJwt.getSubject()).thenReturn("auth0|testUserId");
//
//        // 여기서 실제 사용되지 않는 Mock 설정이 있는지 확인하고 제거할 것!
//        when(entityFinderService.findUserByJwt(mockJwt)).thenReturn(new com.auth0.json.mgmt.users.User());
//        lenient().when(entityFinderService.findProjectById(anyString())).thenReturn(mockProject);
//        lenient().doNothing().when(entityFinderService).validateProceedingsDto(validDto);
//    }
//}
