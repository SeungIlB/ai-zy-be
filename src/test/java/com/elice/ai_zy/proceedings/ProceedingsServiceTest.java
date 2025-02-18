package com.elice.ai_zy.proceedings;

import static com.elice.ai_zy.proceedings.dto.ProceedingsTags.일반;
import static com.elice.ai_zy.projects.entity.ProjectTag.개발;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.proceedings.dto.CreateProceedingsDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
import com.elice.ai_zy.proceedings.service.ProceedingsService;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.repository.ProjectRepository;
import com.elice.ai_zy.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class ProceedingsServiceTest {

    @Mock
    private ProceedingsRepository proceedingsRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private ProceedingsService proceedingsService;

    private Project project;
    private Proceedings proceedings;
    private User user;
    private Jwt jwt;

    @BeforeEach
    void setUp() {
        project = new Project();
        project.setId("1");
        project.setTitle("Test Project");
        project.setDescription("Test Description");
        project.setTag(개발);

        proceedings = Proceedings.builder()
                .proceedingsId("101")
                .title("Test Proceedings")
                .contents("Test Contents")
                .tags(일반)
                .owner("user1")
                .attendeeNames(List.of("user1", "user2"))
                .project(project)
                .createdAt(LocalDateTime.now())
                .build();

        user = mock(User.class);
        jwt = mock(Jwt.class);
    }

    @Test
    void createProceedings_Success() {
        CreateProceedingsDTO dto = new CreateProceedingsDTO("New Meeting", "Details", 일반, "testUser", List.of("user1", "user2"), LocalDateTime.now());

        when(jwt.getSubject()).thenReturn("auth0|123");
        when(userService.findUserByAuth0Id("auth0|123")).thenReturn(user);
        when(user.getName()).thenReturn("testUser");
        when(projectRepository.findById("1")).thenReturn(Optional.of(project));
        when(proceedingsRepository.save(any(Proceedings.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Proceedings result = proceedingsService.createProceedings(dto, "1", jwt);

        assertNotNull(result);
        assertEquals("New Meeting", result.getTitle());
        verify(proceedingsRepository).save(any(Proceedings.class));
    }


    @Test
    void readProceedingById_NotFound() {
        when(projectRepository.findById("1")).thenReturn(Optional.of(project));
        when(proceedingsRepository.findById("101")).thenReturn(Optional.empty());

        assertThrows(CustomException.class, () -> proceedingsService.readProceedingById("1", "101"));
    }

    @Test
    void deleteProceeding_Success() {
        when(projectRepository.findById("1")).thenReturn(Optional.of(project));
        when(proceedingsRepository.findById("101")).thenReturn(Optional.of(proceedings));
        doNothing().when(proceedingsRepository).delete(proceedings);

        String result = proceedingsService.deleteProceeding("101", "1");
        assertEquals("101", result);
        verify(proceedingsRepository).delete(proceedings);
    }

    @Test
    void createProceedings_Fail_ProjectIdNull() {
        CreateProceedingsDTO dto = new CreateProceedingsDTO("New Meeting", "Details", 일반, "testUser", List.of("user1", "user2"), LocalDateTime.now());

        when(jwt.getSubject()).thenReturn("auth0|123");

        CustomException  exception = assertThrows(CustomException.class, () ->
                proceedingsService.createProceedings(dto, null, jwt)
        );

        assertEquals(ErrorType.UNAUTHORIZED, exception.getErrorType());
    }

    @Test
    void createProceedings_Fail_UserNotFound() {
        CreateProceedingsDTO dto = new CreateProceedingsDTO("New Meeting", "Details", 일반, null, List.of("user1", "user2"), LocalDateTime.now());

        when(jwt.getSubject()).thenReturn("auth0|123");
        when(userService.findUserByAuth0Id("auth0|123")).thenReturn(null);

        Exception exception = assertThrows(CustomException.class, () ->
                proceedingsService.createProceedings(dto, "1", jwt)
        );

        assertEquals(ErrorType.UNAUTHORIZED, ((CustomException) exception).getErrorType());
    }
}