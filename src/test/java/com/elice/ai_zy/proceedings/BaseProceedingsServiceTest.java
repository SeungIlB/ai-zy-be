package com.elice.ai_zy.proceedings;

import com.elice.ai_zy.global.service.EntityFinderService;
import com.elice.ai_zy.proceedings.dto.CreateProceedingsDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static com.elice.ai_zy.global.tag.GlobalTag.개발;
import static com.elice.ai_zy.global.tag.GlobalTag.일반;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

abstract class BaseProceedingsServiceTest {
    @Mock
    protected ProceedingsRepository proceedingsRepository;

    @Mock
    protected EntityFinderService entityFinderService;

    @Mock
    protected CreateProceedingsDTO validDto;

    @Mock
    protected Project mockProject;

    @Mock
    protected Jwt mockJwt;

    @Mock
    protected Proceedings mockProceeding;

    @Mock
    protected com.auth0.json.mgmt.users.User mockUser;

    protected String proceedingId;  // @Mock 제거하고 실제 값으로 설정
    protected String projectId;  // @Mock 제거하고 실제 값으로 설정

    @BeforeEach
    void setUp() {
        // CreateProceedingsDTO 설정
        validDto = CreateProceedingsDTO.builder()
                .title("회의 제목")
                .contents("회의 내용이 최소 10자 이상이어야 합니다.")
                .tags(일반)
                .ownerName("김민수")
                .attendees(List.of("김민수", "박수빈"))
                .build();

        // Project 설정
        mockProject = new Project();
        mockProject.setId(UUID.randomUUID().toString());
        mockProject.setTitle("테스트 프로젝트");
        mockProject.setDescription("테스트 프로젝트 설명");
        mockProject.setTag(개발);

        // Jwt 설정
        mockJwt = mock(Jwt.class);
        lenient().when(mockJwt.getSubject()).thenReturn("auth0|testUserId");

        // EntityFinderService 설정
        lenient().when(entityFinderService.findUserByJwt(mockJwt)).thenReturn(new com.auth0.json.mgmt.users.User());
        lenient().when(entityFinderService.findProjectById(anyString())).thenReturn(mockProject);
        lenient().doNothing().when(entityFinderService).validateProceedingsDto(validDto);
        lenient().when(entityFinderService.findProceedingsById(proceedingId)).thenReturn(mockProceeding);


        // Proceedings 설정
        mockProceeding = Proceedings.builder()
                .proceedingsId(UUID.randomUUID().toString())  // 실제 UUID 값으로 설정
                .title("회의 제목")
                .contents("회의 내용")
                .tags(일반)
                .build();

        proceedingId = mockProceeding.getProceedingsId();  // 실제 값을 사용
        projectId = mockProject.getId();  // 실제 값을 사용

        // Repository mock 설정
        // 실제 Proceedings 객체를 사용하여 save() 호출
        lenient().when(proceedingsRepository.save(any(Proceedings.class))).thenReturn(mockProceeding);
    }
}
