package com.elice.ai_zy.project;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.projects.converter.ProjectDtoConverter;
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
import com.elice.ai_zy.user.service.UserService;
import jakarta.mail.MessagingException;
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

import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class ProjectServiceTest {
//    @Mock
//    private ProjectRepository projectRepository;
//
//    @Mock
//    private UserRoleRepository userRoleRepository;
//
//    @Mock
//    private UserService userService;
//
//    @Mock
//    private ProjectDtoConverter projectDtoConverter;
//
//    @Mock
//    private Jwt jwt;
//
//    @InjectMocks
//    private ProjectServiceImpl projectService;
//
//    private ProjectPostDto projectPostDto;
//    private Project project;
//    private UserRole userRole;
//    private User auth0User;
//    private ProjectResponseDto projectResponseDto;
//    private ProjectDetailResponseDto projectDetailResponseDto;
//
//    private final String AUTH0_ID = "google-oauth2|109797658569228538065";
//    private final String PROJECT_ID = "test-project-id";
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//
//        projectPostDto = new ProjectPostDto();
//        projectPostDto.setTitle("Test Project");
//        projectPostDto.setDescription("Test Description");
//        projectPostDto.setTag(ProjectTag.개발);
//
//        project = new Project();
//        project.setId(PROJECT_ID);
//        project.setTitle("Test Project");
//        project.setDescription("Test Description");
//        project.setTag(ProjectTag.개발);
//        project.setCreatedAt(LocalDateTime.now());
//        project.setUpdatedAt(LocalDateTime.now());
//
//        userRole = new UserRole();
//        userRole.setProject(project);
//        userRole.setAuth0Id(AUTH0_ID);
//        userRole.setRole(Role.MANAGER);
//
//        auth0User = mock(User.class);
//        when(auth0User.getName()).thenReturn("Test User");
//
//        projectResponseDto = new ProjectResponseDto();
//        projectResponseDto.setId(PROJECT_ID);
//        projectResponseDto.setTitle("Test Project");
//        projectResponseDto.setDescription("Test Description");
//        projectResponseDto.setTag(ProjectTag.개발);
//
//        projectDetailResponseDto = new ProjectDetailResponseDto();
//        projectDetailResponseDto.setId(PROJECT_ID);
//        projectDetailResponseDto.setTitle("Test Project");
//        projectDetailResponseDto.setCreatedAt(LocalDateTime.now());
//        projectDetailResponseDto.setUpdatedAt(LocalDateTime.now());
//
//        when(jwt.getSubject()).thenReturn(AUTH0_ID);
//    }
//
//    @Test
//    @DisplayName("✅ 프로젝트 생성 성공")
//    void testPostProject() throws MessagingException, UnsupportedEncodingException {
//        when(projectRepository.save(any(Project.class))).thenReturn(project);
//        when(userRoleRepository.save(any(UserRole.class))).thenReturn(userRole);
//
//        ResponseEntity<?> response = projectService.postProject(projectPostDto, jwt);
//
//        assertEquals(200, response.getStatusCodeValue());
//        verify(projectRepository, times(1)).save(any(Project.class));
//        verify(userRoleRepository, times(1)).save(any(UserRole.class));
//    }

//    @Test
//    @DisplayName("✅ 프로젝트 조회 성공")
//    void testSelectAllProject() {
//        List<UserRole> userRoles = Collections.singletonList(userRole);
//        List<Project> projects = Collections.singletonList(project);
//        Page<Project> projectPage = new PageImpl<>(projects);
//        Set<String> userIds = new HashSet<>(Collections.singletonList(AUTH0_ID));
//        Set<String> userNames = new HashSet<>(Collections.singletonList("Test User"));
//
//        when(userRoleRepository.findByAuth0Id(AUTH0_ID)).thenReturn(userRoles);
//        when(projectRepository.findAllByIdIn(any(), any(PageRequest.class))).thenReturn(projectPage);
//        when(userRoleRepository.findAuth0IdByProjectIdAndRole(any(), eq(Role.MANAGER))).thenReturn(AUTH0_ID);
//        when(userRoleRepository.findAuth0IdByProjectId(any())).thenReturn(userIds);
//        when(userService.findUserByAuth0Id(AUTH0_ID)).thenReturn(auth0User);
//        when(projectDtoConverter.convertToBasicDto(any(Project.class))).thenReturn(projectResponseDto);
//
//        Page<ProjectResponseDto> result = projectService.selectAllProject(AUTH0_ID, 0);
//
//        assertNotNull(result);
//        assertEquals(1, result.getContent().size());
//        verify(userService, times(1)).findUserByAuth0Id(any());
//    }

//    @Test
//    @DisplayName("✅ 프로젝트 상세 조회 성공")
//    void testDetailViewProject() {
//        Set<String> userIds = new HashSet<>(Collections.singletonList(AUTH0_ID));
//        Set<String> userNames = new HashSet<>(Collections.singletonList("Test User"));
//
//        when(projectRepository.findById(PROJECT_ID)).thenReturn(Optional.of(project));
//        when(userRoleRepository.findAuth0IdByProjectIdAndRole(PROJECT_ID, Role.MANAGER)).thenReturn(AUTH0_ID);
//        when(userRoleRepository.findAuth0IdByProjectId(PROJECT_ID)).thenReturn(userIds);
//        when(userService.findUserByAuth0Id(AUTH0_ID)).thenReturn(auth0User);
//        when(projectDtoConverter.convertToDetailDto(any())).thenReturn(projectDetailResponseDto);
//
//        ProjectDetailResponseDto result = projectService.detailViewProject(PROJECT_ID);
//
//        assertNotNull(result);
//        verify(projectDtoConverter, times(1)).convertToDetailDto(any());
//        verify(userService, times(1)).findUserByAuth0Id(AUTH0_ID);
//    }

//    @Test
//    @DisplayName("✅ 프로젝트 수정 성공")
//    void testUpdateProject() {
//        when(projectRepository.findById(PROJECT_ID)).thenReturn(Optional.of(project));
//        when(projectRepository.save(any(Project.class))).thenReturn(project);
//
//        ResponseEntity<?> response = projectService.updateProject(projectPostDto, PROJECT_ID);
//
//        assertEquals(200, response.getStatusCodeValue());
//        verify(projectRepository, times(1)).save(any(Project.class));
//    }
//
//    @Test
//    @DisplayName("✅ 프로젝트 삭제 성공")
//    void testDeleteProject() {
//        doNothing().when(projectRepository).deleteById(PROJECT_ID);
//
//        ResponseEntity<?> response = projectService.deleteProject(PROJECT_ID);
//
//        assertEquals(200, response.getStatusCodeValue());
//        verify(projectRepository, times(1)).deleteById(PROJECT_ID);
//    }
}