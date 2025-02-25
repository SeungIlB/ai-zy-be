package com.elice.ai_zy.invite;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.invite.dto.ChangeRequestDto;
import com.elice.ai_zy.invite.service.impl.InviteServiceImpl;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.repository.ProjectRepository;
import com.elice.ai_zy.user.entity.Role;
import com.elice.ai_zy.user.entity.UserRole;
import com.elice.ai_zy.user.repository.UserRoleRepository;
import com.elice.ai_zy.user.service.UserService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InviteServiceTest {

//    @Mock
//    private JavaMailSender emailSender;
//
//    @Mock
//    private UserRoleRepository userRoleRepository;
//
//    @Mock
//    private UserService userService;
//
//    @Mock
//    private ProjectRepository projectRepository;
//
//    @InjectMocks
//    private InviteServiceImpl inviteService;
//
//    @Mock
//    private MimeMessage mimeMessage;
//
//    private final String testEmail = "nerostarin@gmail.com";
//    private final String testProjectId = "5d499601-5931-4d80-b112-66260430f360";
//    private final String testSecretKey = "testSecretKeyLongEnoughForJwtSigning12345678";
//
//    @BeforeEach
//    void setUp() {
//        ReflectionTestUtils.setField(inviteService, "secretKey", testSecretKey);
//        ReflectionTestUtils.setField(inviteService, "tokenExpirationTime", 86400000L);
//    }
//
//    @Test
//    @DisplayName("✅ 토큰생성 성공")
//    void testProvideToken() {
//        // When
//        String token = inviteService.provideToken(testEmail, testProjectId);
//
//        // Then
//        assertNotNull(token);
//
//        // Verify token contents
//        Claims claims = Jwts.parser()
//                .setSigningKey(testSecretKey)
//                .parseClaimsJws(token)
//                .getBody();
//
//        assertEquals(testEmail, claims.getSubject());
//        assertEquals(testProjectId, claims.get("projectId"));
//        assertNotNull(claims.getIssuedAt());
//        assertNotNull(claims.getExpiration());
//    }
//
//    @Test
//    @DisplayName("✅ 이메일 보내기 성공")
//    void testSendEmail() throws Exception {
//        // Given
//        when(emailSender.createMimeMessage()).thenReturn(mimeMessage);
//
//        // When
//        ResponseEntity<?> response = inviteService.sendEmail("  " + testEmail + " ", testProjectId);
//
//        // Then
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertTrue(response.getBody().toString().contains(testEmail));
//
//        // Verify email was sent
//        verify(emailSender, times(1)).send(any(MimeMessage.class));
//    }
//
//    @Test
//    @DisplayName("✅ 이메일 폼 생성 테스트")
//    void testCreateEmailForm() throws Exception {
//        // Given
//        String token = "testToken123";
//        when(emailSender.createMimeMessage()).thenReturn(mimeMessage);
//
//        // When
//        MimeMessage result = inviteService.createEmailForm(testEmail, token);
//
//        // Then
//        assertNotNull(result);
//        // Since we're mocking the MimeMessage, we can only verify that the helper methods were called
//        verify(emailSender, times(1)).createMimeMessage();
//    }
//
//    @Test
//    @DisplayName("✅ 초대 수락 성공")
//    void testAcceptRequest_Success() {
//        // Given
//        String token = inviteService.provideToken(testEmail, testProjectId);
//
//        User mockUser = mock(User.class);
//        when(mockUser.getId()).thenReturn("auth0_123");
//        when(userService.findUserByEmail(testEmail)).thenReturn(mockUser);
//
//        Project mockProject = mock(Project.class);
//        when(projectRepository.findById(testProjectId)).thenReturn(Optional.of(mockProject));
//
//        // When
//        ResponseEntity<?> response = inviteService.acceptRequest(token);
//
//        // Then
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertEquals("환영합니다", response.getBody());
//
//        // Verify user role was saved
//        ArgumentCaptor<UserRole> userRoleCaptor = ArgumentCaptor.forClass(UserRole.class);
//        verify(userRoleRepository).save(userRoleCaptor.capture());
//
//        UserRole savedUserRole = userRoleCaptor.getValue();
//        assertEquals(mockProject, savedUserRole.getProject());
//        assertEquals("auth0_123", savedUserRole.getAuth0Id());
//        assertEquals(Role.MEMBER, savedUserRole.getRole());
//    }
//
//    @Test
//    @DisplayName("❌ 초대 수락 실패 - 사용자 없음")
//    void testAcceptRequest_UserNotFound() {
//        // Given
//        String token = inviteService.provideToken(testEmail, testProjectId);
//        when(userService.findUserByEmail(testEmail)).thenReturn(null);
//
//        // When
//        ResponseEntity<?> response = inviteService.acceptRequest(token);
//
//        // Then
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertTrue(response.getBody().toString().contains("가입이 되어있지 않은 메일"));
//
//        // Verify no user role was saved
//        verify(userRoleRepository, never()).save(any(UserRole.class));
//    }
//
//    @Test
//    @DisplayName("✅ 멤버 삭제 성공")
//    void testDeleteMember_Success() {
//        // Given
//        Jwt jwt = createMockJwt("auth0_123");
//        when(userRoleRepository.deleteByAuth0IdAndProjectId(anyString(), anyString())).thenReturn(1);
//
//        // When
//        ResponseEntity<?> response = inviteService.deleteMember(testProjectId, jwt);
//
//        // Then
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertEquals("성공적으로 삭제 하였습니다", response.getBody());
//    }
//
//    @Test
//    @DisplayName("❌ 멤버 삭제 실패 - 찾을 수 없음")
//    void testDeleteMember_NotFound() {
//        // Given
//        Jwt jwt = createMockJwt("auth0_123");
//        when(userRoleRepository.deleteByAuth0IdAndProjectId(anyString(), anyString())).thenReturn(0);
//
//        // When
//        ResponseEntity<?> response = inviteService.deleteMember(testProjectId, jwt);
//
//        // Then
//        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
//        assertEquals("해당 유저를 삭제 하지 못하였습니다", response.getBody());
//    }
//
//    @Test
//    @DisplayName("✅ 역할 업데이트 성공")
//    void testUpdateRole_Success() {
//        // Given
//        Jwt jwt = createMockJwt("old_pm_id");
//        ChangeRequestDto changeRequestDto = new ChangeRequestDto();
//        changeRequestDto.setEmail("new_pm@example.com");
//        changeRequestDto.setProjectId(testProjectId);
//
//        UserRole oldPmRole = new UserRole();
//        oldPmRole.setAuth0Id("old_pm_id");
//        oldPmRole.setRole(Role.MANAGER);
//
//        UserRole newPmRole = new UserRole();
//        newPmRole.setAuth0Id("new_pm_id");
//        newPmRole.setRole(Role.MEMBER);
//
//        User newPmUser = mock(User.class);
//        when(newPmUser.getId()).thenReturn("new_pm_id");
//
//        when(userRoleRepository.findByAuth0IdAndProjectId("old_pm_id", testProjectId))
//                .thenReturn(Optional.of(oldPmRole));
//        when(userService.findUserByEmail("new_pm@example.com")).thenReturn(newPmUser);
//        when(userRoleRepository.findByAuth0IdAndProjectId("new_pm_id", testProjectId))
//                .thenReturn(Optional.of(newPmRole));
//
//        // When
//        ResponseEntity<?> response = inviteService.updateRole(changeRequestDto, jwt);
//
//        // Then
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertEquals("권한이 성공적으로 위임되었습니다.", response.getBody());
//
//        assertEquals(Role.MEMBER, oldPmRole.getRole());
//        assertEquals(Role.MANAGER, newPmRole.getRole());
//
//        verify(userRoleRepository).save(oldPmRole);
//        verify(userRoleRepository).save(newPmRole);
//    }
//
//    @Test
//    @DisplayName("❌ 역할 업데이트 실패 - 기존 PM 없음")
//    void testUpdateRole_OldPmNotFound() {
//        // Given
//        Jwt jwt = createMockJwt("old_pm_id");
//        ChangeRequestDto changeRequestDto = new ChangeRequestDto();
//        changeRequestDto.setEmail("new_pm@example.com");
//        changeRequestDto.setProjectId(testProjectId);
//
//        when(userRoleRepository.findByAuth0IdAndProjectId("old_pm_id", testProjectId))
//                .thenReturn(Optional.empty());
//
//        // When
//        ResponseEntity<?> response = inviteService.updateRole(changeRequestDto, jwt);
//
//        // Then
//        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
//        assertTrue(response.getBody().toString().contains("현재 PM을 찾을 수 없습니다"));
//
//        verify(userRoleRepository, never()).save(any(UserRole.class));
//    }
//
//    @Test
//    @DisplayName("❌ 역할 업데이트 실패 - 새 PM 없음")
//    void testUpdateRole_NewPmNotFound() {
//        // Given
//        Jwt jwt = createMockJwt("old_pm_id");
//        ChangeRequestDto changeRequestDto = new ChangeRequestDto();
//        changeRequestDto.setEmail("new_pm@example.com");
//        changeRequestDto.setProjectId(testProjectId);
//
//        UserRole oldPmRole = new UserRole();
//        oldPmRole.setAuth0Id("old_pm_id");
//        oldPmRole.setRole(Role.MANAGER);
//
//        User newPmUser = mock(User.class);
//        when(newPmUser.getId()).thenReturn("new_pm_id");
//
//        when(userRoleRepository.findByAuth0IdAndProjectId("old_pm_id", testProjectId))
//                .thenReturn(Optional.of(oldPmRole));
//        when(userService.findUserByEmail("new_pm@example.com")).thenReturn(newPmUser);
//        when(userRoleRepository.findByAuth0IdAndProjectId("new_pm_id", testProjectId))
//                .thenReturn(Optional.empty());
//
//        // When
//        ResponseEntity<?> response = inviteService.updateRole(changeRequestDto, jwt);
//
//        // Then
//        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
//        assertTrue(response.getBody().toString().contains("새로운 PM으로 지정할 사용자를 찾을 수 없습니다"));
//
//        verify(userRoleRepository, never()).save(any(UserRole.class));
//    }
//
//    private Jwt createMockJwt(String subject) {
//        Map<String, Object> headers = new HashMap<>();
//        headers.put("alg", "HS256");
//
//        Map<String, Object> claims = new HashMap<>();
//        claims.put("sub", subject);
//
//        return new Jwt("token", null, null, headers, claims);
//    }
}