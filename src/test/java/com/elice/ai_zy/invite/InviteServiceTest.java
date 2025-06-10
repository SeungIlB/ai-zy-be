package com.elice.ai_zy.invite;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.invite.dto.ChangeRequestDto;
import com.elice.ai_zy.invite.service.impl.InviteServiceImpl;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.repository.ProjectRepository;
import com.elice.ai_zy.user.entity.Role;
import com.elice.ai_zy.user.entity.UserRole;
import com.elice.ai_zy.user.repository.UserRoleRepository;
import com.elice.ai_zy.user.service.impl.UserServiceImpl;
import ch.qos.logback.classic.Logger;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class InviteServiceTest {

    @Mock
    private JavaMailSender emailSender;

    @Mock
    private UserRoleRepository userRoleRepository;

    @Mock
    private UserServiceImpl userService;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private MimeMessage mimeMessage;

    @Mock
    private Jwt jwt;

    @InjectMocks
    private InviteServiceImpl inviteService;

    private Project project;
    private UserRole userRole;
    private User user;
    private String token;
    private String email;
    private String projectId;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        ReflectionTestUtils.setField(inviteService, "secretKey", "testSecretKeyWithMinimum256BitsForHS256SignatureAlgorithm");
        ReflectionTestUtils.setField(inviteService, "tokenExpirationTime", 86400000L);

        Logger mockLogger = (Logger) LoggerFactory.getLogger(InviteServiceImpl.class);
        ReflectionTestUtils.setField(inviteService, "log", mockLogger);

        email = "test@example.com";
        projectId = "test-project-id";

        project = new Project();
        project.setId(projectId);
        project.setTitle("Test Project");

        user = mock(User.class);
        when(user.getId()).thenReturn("auth0|123456789");
        when(user.getEmail()).thenReturn(email);

        userRole = new UserRole();
        userRole.setAuth0Id("auth0|123456789");
        userRole.setProject(project);
        userRole.setRole(Role.MEMBER);

        token = inviteService.provideToken(email, projectId);

        when(jwt.getSubject()).thenReturn("auth0|123456789");
        when(emailSender.createMimeMessage()).thenReturn(mimeMessage);
    }

    @Test
    @DisplayName("✅ 이메일 전송 성공")
    void testSendEmailAsync() throws ExecutionException, InterruptedException {
        doNothing().when(emailSender).send(any(MimeMessage.class));

        CompletableFuture<Void> future = inviteService.sendEmailAsync(email, projectId);

        future.get(); // Wait for completion
        verify(emailSender, times(1)).send(any(MimeMessage.class));
    }

    @Test
    @DisplayName("✅ 초대 수락 성공")
    void testAcceptRequest() {
        when(userService.findUserByEmail(eq(email))).thenReturn(user);
        when(userRoleRepository.findByAuth0IdAndProjectId(user.getId(), projectId)).thenReturn(Optional.empty());
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(userRoleRepository.save(any(UserRole.class))).thenReturn(userRole);

        ResponseEntity<?> response = inviteService.acceptRequest(token);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("환영합니다", response.getBody());
        verify(userRoleRepository, times(1)).save(any(UserRole.class));
    }

    @Test
    @DisplayName("❌ 초대 수락 실패 - 회원가입 안 된 사용자")
    void testAcceptRequest_NotSignedMember() {
        when(userService.findUserByEmail(eq(email))).thenReturn(null);

        CustomException exception = assertThrows(CustomException.class, () -> {
            inviteService.acceptRequest(token);
        });

        assertEquals(ErrorType.NOT_SIGN_MEMBER, exception.getErrorType());
    }

    @Test
    @DisplayName("❌ 초대 수락 실패 - 이미 프로젝트에 가입됨")
    void testAcceptRequest_AlreadyJoinedProject() {
        when(userService.findUserByEmail(eq(email))).thenReturn(user);
        when(userRoleRepository.findByAuth0IdAndProjectId(user.getId(), projectId)).thenReturn(Optional.of(userRole));

        CustomException exception = assertThrows(CustomException.class, () -> {
            inviteService.acceptRequest(token);
        });

        assertEquals(ErrorType.ALREADY_JOIN_PROJECT, exception.getErrorType());
    }

    @Test
    @DisplayName("❌ 초대 수락 실패 - 프로젝트 찾을 수 없음")
    void testAcceptRequest_ProjectNotFound() {
        when(userService.findUserByEmail(eq(email))).thenReturn(user);
        when(userRoleRepository.findByAuth0IdAndProjectId(user.getId(), projectId)).thenReturn(Optional.empty());
        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        CustomException exception = assertThrows(CustomException.class, () -> {
            inviteService.acceptRequest(token);
        });

        assertEquals(ErrorType.PROJECT_NOT_FOUND, exception.getErrorType());
    }

    @Test
    @DisplayName("✅ 멤버 삭제 성공")
    void testDeleteMember() {
        // Set up mock for projectRepository
        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(userRoleRepository.deleteByAuth0IdAndProjectId(jwt.getSubject(), projectId)).thenReturn(1);

        ResponseEntity<?> response = inviteService.deleteMember(projectId, jwt);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("200", response.getBody());
    }

    @Test
    @DisplayName("❌ 멤버 삭제 실패 - 멤버 아님")
    void testDeleteMember_NotMember() {
        // Set up mock for projectRepository to avoid NPE
        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(userRoleRepository.deleteByAuth0IdAndProjectId(jwt.getSubject(), projectId)).thenReturn(0);

        CustomException exception = assertThrows(CustomException.class, () -> {
            inviteService.deleteMember(projectId, jwt);
        });

        // Updated to use DELETE_NOT_MEMBER instead of REMOVE_NOT_MEMBER
        assertEquals(ErrorType.DELETE_NOT_MEMBER, exception.getErrorType());
    }

    @Test
    @DisplayName("✅ 권한 변경 성공")
    void testUpdateRole() {
        ChangeRequestDto changeRequestDto = new ChangeRequestDto();
        changeRequestDto.setProjectId(projectId);
        changeRequestDto.setEmail("newmanager@example.com");

        UserRole oldPmRole = new UserRole();
        oldPmRole.setAuth0Id(jwt.getSubject());
        oldPmRole.setProject(project);
        oldPmRole.setRole(Role.MANAGER);

        User newPmUser = mock(User.class);
        when(newPmUser.getId()).thenReturn("auth0|987654321");

        UserRole newPmRole = new UserRole();
        newPmRole.setAuth0Id("auth0|987654321");
        newPmRole.setProject(project);
        newPmRole.setRole(Role.MEMBER);

        // Add projectRepository mock to avoid NPE
        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(userRoleRepository.findByAuth0IdAndProjectId(jwt.getSubject(), projectId)).thenReturn(Optional.of(oldPmRole));
        when(userService.findUserByEmail("newmanager@example.com")).thenReturn(newPmUser);
        when(userRoleRepository.findByAuth0IdAndProjectId(newPmUser.getId(), projectId)).thenReturn(Optional.of(newPmRole));
        when(userRoleRepository.save(any(UserRole.class))).thenReturn(oldPmRole).thenReturn(newPmRole);

        ResponseEntity<?> response = inviteService.updateRole(changeRequestDto, jwt);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("권한이 성공적으로 위임되었습니다.", response.getBody());
        assertEquals(Role.MEMBER, oldPmRole.getRole());
        assertEquals(Role.MANAGER, newPmRole.getRole());
        verify(userRoleRepository, times(2)).save(any(UserRole.class));
    }

    @Test
    @DisplayName("❌ 권한 변경 실패 - PM 찾을 수 없음")
    void testUpdateRole_PMNotFound() {
        ChangeRequestDto changeRequestDto = new ChangeRequestDto();
        changeRequestDto.setProjectId(projectId);
        changeRequestDto.setEmail("newmanager@example.com");

        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(userRoleRepository.findByAuth0IdAndProjectId(jwt.getSubject(), projectId)).thenReturn(Optional.empty());

        CustomException exception = assertThrows(CustomException.class, () -> {
            inviteService.updateRole(changeRequestDto, jwt);
        });

        assertEquals(ErrorType.UPDATE_NOT_ROLE, exception.getErrorType());
    }

    @Test
    @DisplayName("❌ 권한 변경 실패 - 새 PM 찾을 수 없음")
    void testUpdateRole_NewPMNotFound() {
        ChangeRequestDto changeRequestDto = new ChangeRequestDto();
        changeRequestDto.setProjectId(projectId);
        changeRequestDto.setEmail("newmanager@example.com");

        UserRole oldPmRole = new UserRole();
        oldPmRole.setAuth0Id(jwt.getSubject());
        oldPmRole.setProject(project);
        oldPmRole.setRole(Role.MANAGER);

        User newPmUser = mock(User.class);
        when(newPmUser.getId()).thenReturn("auth0|987654321");

        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(userRoleRepository.findByAuth0IdAndProjectId(jwt.getSubject(), projectId)).thenReturn(Optional.of(oldPmRole));
        when(userService.findUserByEmail("newmanager@example.com")).thenReturn(newPmUser);
        when(userRoleRepository.findByAuth0IdAndProjectId(newPmUser.getId(), projectId)).thenReturn(Optional.empty());

        CustomException exception = assertThrows(CustomException.class, () -> {
            inviteService.updateRole(changeRequestDto, jwt);
        });

        assertEquals(ErrorType.UPDATE_NOT_ROLE, exception.getErrorType());
    }

    @Test
    @DisplayName("✅ 토큰 생성 성공")
    void testProvideToken() {
        String generatedToken = inviteService.provideToken(email, projectId);

        assertNotNull(generatedToken);
        assertTrue(generatedToken.length() > 0);
    }
}