//package com.elice.ai_zy.proceedings;
//
//import com.elice.ai_zy.global.exception.CustomException;
//import com.elice.ai_zy.global.exception.ErrorType;
//import com.elice.ai_zy.proceedings.dto.BaseProceedingsDTO;
//import com.elice.ai_zy.proceedings.dto.CreateProceedingsDTO;
//import com.elice.ai_zy.proceedings.entity.Proceedings;
//import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
//import com.elice.ai_zy.proceedings.service.impl.CreateAndUpdateProceedingsServiceImpl;
//import com.elice.ai_zy.projects.entity.Project;
//import com.elice.ai_zy.global.service.EntityFinderService;
//import com.elice.ai_zy.user.service.UserService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.security.oauth2.jwt.Jwt;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.UUID;
//
//import static com.elice.ai_zy.global.tag.GlobalTag.개발;
//import static com.elice.ai_zy.global.tag.GlobalTag.일반;
//import static org.assertj.core.api.Assertions.assertThat;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class CreateProceedingsServiceTest {
//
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
//
//
//    @Test
//    void createProceedings_성공_테스트() {
//        // given
//        Proceedings proceedings = Proceedings.builder()
//                .title(validDto.getTitle())
//                .contents(validDto.getContents())
//                .tags(validDto.getTags())
//                .owner(validDto.getOwnerName())
//                .attendeeNames(validDto.getAttendees())
//                .project(mockProject)
//                .createdAt(LocalDateTime.now())
//                .build();
//
//        when(proceedingsRepository.save(any(Proceedings.class))).thenReturn(proceedings);
//
//        // when
//        Proceedings result = createProceedingsService.createProceedings(validDto, mockProject.getId(), mockJwt);
//
//        // then
//        assertThat(result).isNotNull();
//        assertThat(result.getTitle()).isEqualTo(validDto.getTitle());
//        assertThat(result.getOwner()).isEqualTo(validDto.getOwnerName());
//        verify(proceedingsRepository, times(1)).save(any(Proceedings.class));
//    }
//
//    @Test
//    void createProceedings_프로젝트없음_예외발생() {
//        // given
//        when(entityFinderService.findProjectById("invalidProjectId"))
//                .thenThrow(new CustomException(ErrorType.PROJECT_NOT_FOUND));
//
//        // when & then
//        CustomException exception = assertThrows(CustomException.class,
//                () -> createProceedingsService.createProceedings(validDto, "invalidProjectId", mockJwt));
//
//        assertThat(exception.getErrorType()).isEqualTo(ErrorType.PROJECT_NOT_FOUND);
//    }
//
//    @Test
//    void createProceedings_유저없음_예외발생() {
//        // given
//        when(entityFinderService.findUserByJwt(mockJwt))
//                .thenThrow(new CustomException(ErrorType.UNAUTHORIZED));
//
//        // when & then
//        CustomException exception = assertThrows(CustomException.class,
//                () -> createProceedingsService.createProceedings(validDto, mockProject.getId(), mockJwt));
//
//        assertThat(exception.getErrorType()).isEqualTo(ErrorType.UNAUTHORIZED);
//    }
//
//    @Test
//    void createProceedings_유효하지않은DTO_예외발생() {
//        // given
//        doThrow(new CustomException(ErrorType.INVALID_PROCEEDINGS_DTO))
//                .when(entityFinderService).validateProceedingsDto(any(BaseProceedingsDTO.class));
//
//        // when & then
//        CustomException exception = assertThrows(CustomException.class,
//                () -> createProceedingsService.createProceedings(validDto, mockProject.getId(), mockJwt));
//
//        assertThat(exception.getErrorType()).isEqualTo(ErrorType.INVALID_PROCEEDINGS_DTO);
//    }
//}
