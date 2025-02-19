package com.elice.ai_zy.project;

import com.auth0.client.mgmt.ManagementAPI;
import com.auth0.exception.Auth0Exception;
import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.projects.dto.ProjectDetailResponseDto;
import com.elice.ai_zy.projects.dto.ProjectPostDto;
import com.elice.ai_zy.projects.dto.ProjectResponseDto;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.entity.ProjectTag;
import com.elice.ai_zy.projects.repository.ProjectRepository;
import com.elice.ai_zy.projects.service.impl.ProjectServiceImpl;
import com.elice.ai_zy.user.entity.Role;
import com.elice.ai_zy.user.entity.UserRole;
import com.elice.ai_zy.user.repository.UserRoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;


public class ProjectServiceTest {
    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRoleRepository userRoleRepository;

    @Mock
    private ManagementAPI managementAPI;

    @Mock
    private Jwt jwt;

    @InjectMocks
    private ProjectServiceImpl projectService;

    private ProjectPostDto projectPostDto;
    private Project project;
    private UserRole userRole;

    private String token = "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCIsImtpZCI6InRpVGJSSDBYTENlLWk2bmpYN3l1dCJ9.eyJodHRwczovL215LWFwcC5leGFtcGxlLmNvbS9lbWFpbCI6Im5lcm9zdGFyaW5AZ21haWwuY29tIiwiaHR0cHM6Ly9teS1hcHAuZXhhbXBsZS5jb20vbmFtZSI6IuydtO2DnOyglSIsImlzcyI6Imh0dHBzOi8vZGV2LTR1YzQ3eTZjMndlcXpjamMuanAuYXV0aDAuY29tLyIsInN1YiI6Imdvb2dsZS1vYXV0aDJ8MTA5Nzk3NjU4NTY5MjI4NTM4MDY1IiwiYXVkIjpbImh0dHBzOi8vZGV2LTR1YzQ3eTZjMndlcXpjamMuanAuYXV0aDAuY29tL2FwaS92Mi8iLCJodHRwczovL2Rldi00dWM0N3k2YzJ3ZXF6Y2pjLmpwLmF1dGgwLmNvbS91c2VyaW5mbyJdLCJpYXQiOjE3Mzk3NzI3MTcsImV4cCI6MTczOTg1OTExNywic2NvcGUiOiJvcGVuaWQgcHJvZmlsZSBlbWFpbCBvZmZsaW5lX2FjY2VzcyIsImF6cCI6ImhqdGFvdkphRXFwNmJSUVZnazg3ak1sMXNVazBHWFpoIn0.Hacmlo4hlOY6VjMMPgQSi98pRpYnWBs4fVgmYR0r9ZoNYv1EIHG5iOPpzjyiiJegHeM_Z6Bxa5Ao3jW8eA05K-WltT7VkRRaRYYEyek1Zn5S55nN-ZWkHKC6yAX8o_H7RkUth_MBYSFQSinsh4trbXeueLofdbmqdjiWqmokWDxTupT6l256AJvFHS-sOsfTF5brYN3nKhPB1ao07QXU8F7EipRxDnX7GnNbBv3fXs5nORMjL4wcZP1Jyetlxu_zVvD-RNc44uPa5172KnUsXrxaWSzZc1lwrm7qkxCrWG2__8InN6d_HVQOITD91l34iQilPQLhawJBi1zrCgNM1A";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // ProjectPostDto 초기화
        projectPostDto = new ProjectPostDto();
        projectPostDto.setTitle("Test Project");
        projectPostDto.setDescription("Test Description");
        projectPostDto.setTag(ProjectTag.개발);

        // Project 초기화
        project = new Project();
        project.setId(UUID.randomUUID().toString());
        project.setTitle("Test Project");
        project.setDescription("Test Description");
        project.setTag(ProjectTag.개발);
        project.setCreatedAt(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());

        // UserRole 초기화
        userRole = new UserRole();
        userRole.setProject(project);
        userRole.setAuth0Id("google-oauth2|109797658569228538065");
        userRole.setRole(Role.MANAGER);

        // JWT mock 설정
        when(jwt.getSubject()).thenReturn("google-oauth2|109797658569228538065");
        when(jwt.getTokenValue()).thenReturn(token);  // Set the JWT token value
    }

    @Test
    @DisplayName("✅ 프로젝트 생성 성공")
    void testPostProject() {
        when(projectRepository.save(any(Project.class))).thenReturn(project);
        when(userRoleRepository.save(any(UserRole.class))).thenReturn(userRole);

        ResponseEntity<?> response = projectService.postProject(projectPostDto, jwt);

        assertEquals(200, response.getStatusCodeValue());
        verify(projectRepository, times(1)).save(any(Project.class));
        verify(userRoleRepository, times(1)).save(any(UserRole.class));
    }
//
//    @Test
//    @DisplayName("✅ 프로젝트 조회 성공")
//    void testSelectAllProject() throws Auth0Exception {
//        // Mock data 설정
//        List<UserRole> userRoles = Collections.singletonList(userRole);
//        List<Project> projects = Collections.singletonList(project);
//        Page<Project> projectPage = new PageImpl<>(projects);
//
//        // Auth0 User mock
//        User auth0User = mock(User.class);
//        when(auth0User.getName()).thenReturn("Test User");
//
//        // Mock 응답 설정
//        when(userRoleRepository.findByAuth0Id("google-oauth2|109797658569228538065")).thenReturn(userRoles);
//        when(projectRepository.findAllByIdIn(any(), any(PageRequest.class))).thenReturn(projectPage);
//        when(userRoleRepository.findAuth0IdByProjectIdAndRole(any(), eq(Role.MANAGER))).thenReturn("google-oauth2|109797658569228538065");
//        when(userRoleRepository.findAuth0IdByProjectId(any())).thenReturn(new HashSet<>(Collections.singletonList("google-oauth2|109797658569228538065")));
//        when(managementAPI.users().get(any(), any()).execute().getBody()).thenReturn(auth0User);
//
//        Page<ProjectResponseDto> result = projectService.selectAllProject("google-oauth2|109797658569228538065", 0);
//
//        assertNotNull(result);
//        assertEquals(1, result.getContent().size());
//        assertEquals(project.getTitle(), result.getContent().get(0).getTitle());
//    }
//
//    @Test
//    @DisplayName("✅ 프로젝트 상세 조회 성공")
//    void testDetailViewProject() throws Auth0Exception {
//        // Mock data 설정
//        when(projectRepository.findById(any())).thenReturn(Optional.of(project));
//        when(userRoleRepository.findAuth0IdByProjectIdAndRole(any(), eq(Role.MANAGER))).thenReturn("google-oauth2|109797658569228538065");
//        when(userRoleRepository.findAuth0IdByProjectId(any())).thenReturn(new HashSet<>(Collections.singletonList("google-oauth2|109797658569228538065")));
//
//        // Auth0 User mock
//        User auth0User = mock(User.class);
//        when(auth0User.getName()).thenReturn("Test User");
//        when(managementAPI.users().get(any(), any()).execute().getBody()).thenReturn(auth0User);
//
//        ProjectDetailResponseDto result = projectService.detailViewProject(project.getId());
//
//        assertNotNull(result);
//        assertEquals(project.getId(), result.getId());
//        assertEquals(project.getTitle(), result.getTitle());
//    }

    @Test
    @DisplayName("✅ 프로젝트 수정 성공")
    void testUpdateProject() {
        when(projectRepository.findById(any())).thenReturn(Optional.of(project));
        when(projectRepository.save(any(Project.class))).thenReturn(project);

        ResponseEntity<?> response = projectService.updateProject(projectPostDto, project.getId());

        assertEquals(200, response.getStatusCodeValue());
        verify(projectRepository, times(1)).save(any(Project.class));
    }

    @Test
    @DisplayName("✅ 프로젝트 삭제 성공")
    void testDeleteProject() {
        doNothing().when(projectRepository).deleteById(any());

        ResponseEntity<?> response = projectService.deleteProject(project.getId());

        assertEquals(200, response.getStatusCodeValue());
        verify(projectRepository, times(1)).deleteById(any());
    }
}