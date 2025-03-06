package com.elice.ai_zy.project;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.global.tag.GlobalTag;
import com.elice.ai_zy.invite.service.InviteService;
import com.elice.ai_zy.projects.converter.ProjectDtoConverter;
import com.elice.ai_zy.projects.dto.ProjectPostDto;
import com.elice.ai_zy.projects.dto.ProjectResponseDto;
import com.elice.ai_zy.projects.dto.ProjectSelectAllDto;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.repository.ProjectRepository;
import com.elice.ai_zy.projects.service.impl.ProjectServiceImpl;
import com.elice.ai_zy.user.entity.Role;
import com.elice.ai_zy.user.entity.UserRole;
import com.elice.ai_zy.user.repository.UserRoleRepository;
import com.elice.ai_zy.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ProjectServiceTest {
    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRoleRepository userRoleRepository;

    @Mock
    private UserService userService;

    @Mock
    private ProjectDtoConverter projectDtoConverter;

    @Mock
    private InviteService inviteService;

    @Mock
    private Jwt jwt;

    @InjectMocks
    private ProjectServiceImpl projectService;

    private ProjectPostDto projectPostDto;
    private Project project;
    private UserRole userRole;
    private User auth0User;
    private ProjectResponseDto projectResponseDto;
    private ProjectSelectAllDto projectSelectAllDto;
    private List<ProjectSelectAllDto> projectSelectAllDtoList;

    private final String AUTH0_ID = "google-oauth2|109797658569228538065";
    private final String PROJECT_ID = "test-project-id";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        projectPostDto = new ProjectPostDto();
        projectPostDto.setTitle("Test Project");
        projectPostDto.setDescription("Test Description");
        projectPostDto.setTag(GlobalTag.개발);
        projectPostDto.setInvitedTeamMembers(Collections.singletonList("test@example.com"));

        project = new Project();
        project.setId(PROJECT_ID);
        project.setTitle("Test Project");
        project.setDescription("Test Description");
        project.setTag(GlobalTag.개발);
        project.setCreatedAt(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());

        userRole = new UserRole();
        userRole.setProject(project);
        userRole.setAuth0Id(AUTH0_ID);
        userRole.setRole(Role.MANAGER);

        auth0User = mock(User.class);
        when(auth0User.getName()).thenReturn("Test User");

        projectSelectAllDto = new ProjectSelectAllDto();
        projectSelectAllDto.setId(PROJECT_ID);
        projectSelectAllDto.setTitle("Test Project");
        projectSelectAllDto.setDescription("Test Description");
        projectSelectAllDto.setTag(GlobalTag.개발);
        projectSelectAllDto.setCreatedAt(LocalDateTime.now());
        projectSelectAllDto.setUpdatedAt(LocalDateTime.now());

        projectSelectAllDtoList = Collections.singletonList(projectSelectAllDto);

        projectResponseDto = new ProjectResponseDto();
        projectResponseDto.setContent(projectSelectAllDtoList);

        when(jwt.getSubject()).thenReturn(AUTH0_ID);
    }

    @Test
    @DisplayName("✅ 프로젝트 생성 성공")
    void testPostProject() throws Exception {
        when(projectRepository.save(any(Project.class))).thenReturn(project);
        when(userRoleRepository.save(any(UserRole.class))).thenReturn(userRole);
        when(inviteService.sendEmailAsync(anyString(), anyString())).thenReturn(CompletableFuture.completedFuture(null));

        ResponseEntity<?> response = projectService.postProject(projectPostDto, jwt);

        assertEquals(200, response.getStatusCodeValue());
        verify(projectRepository, times(1)).save(any(Project.class));
        verify(userRoleRepository, times(1)).save(any(UserRole.class));
    }

    @Test
    @DisplayName("✅ 프로젝트 조회 성공")
    void testSelectAllProject() {
        List<UserRole> userRoles = Collections.singletonList(userRole);
        List<Project> projects = Collections.singletonList(project);
        List<String> projectIds = Collections.singletonList(PROJECT_ID);
        PageRequest pageRequest = PageRequest.of(0, 7, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Project> projectPage = new PageImpl<>(projects, pageRequest, projects.size());

        when(userRoleRepository.findByAuth0Id(AUTH0_ID)).thenReturn(userRoles);
        when(projectRepository.findAllByIdIn(eq(projectIds), any(PageRequest.class))).thenReturn(projectPage);
        when(projectDtoConverter.convertToAllDto(any(Project.class))).thenReturn(projectSelectAllDto);

        ProjectResponseDto result = projectService.selectAllProject(AUTH0_ID, 0);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(PROJECT_ID, result.getContent().get(0).getId());
        verify(projectDtoConverter, times(1)).convertToAllDto(any(Project.class));
    }

    @Test
    @DisplayName("✅ 프로젝트 수정 성공")
    void testUpdateProject() {
        when(projectRepository.findById(PROJECT_ID)).thenReturn(Optional.of(project));
        when(projectRepository.save(any(Project.class))).thenReturn(project);

        ResponseEntity<?> response = projectService.updateProject(projectPostDto, PROJECT_ID);

        assertEquals(200, response.getStatusCodeValue());
        verify(projectRepository, times(1)).findById(PROJECT_ID);
        verify(projectRepository, times(1)).save(any(Project.class));
    }

    @Test
    @DisplayName("✅ 프로젝트 삭제 성공 - 관리자 권한")
    void testDeleteProject_AsManager() {
        when(userRoleRepository.findByAuth0IdAndProjectId(AUTH0_ID, PROJECT_ID))
                .thenReturn(Optional.of(userRole));
        when(projectRepository.findById(PROJECT_ID)).thenReturn(Optional.of(project));

        ResponseEntity<?> response = projectService.deleteProject(PROJECT_ID, AUTH0_ID);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(project.getDeletedAt());
        verify(userRoleRepository, times(1)).findByAuth0IdAndProjectId(AUTH0_ID, PROJECT_ID);
        verify(projectRepository, times(1)).findById(PROJECT_ID);
    }

    @Test
    @DisplayName("❌ 프로젝트 삭제 실패 - 권한 없음")
    void testDeleteProject_NotManager() {
        UserRole memberRole = new UserRole();
        memberRole.setProject(project);
        memberRole.setAuth0Id(AUTH0_ID);
        memberRole.setRole(Role.MEMBER);

        when(userRoleRepository.findByAuth0IdAndProjectId(AUTH0_ID, PROJECT_ID))
                .thenReturn(Optional.of(memberRole));

        CustomException exception = assertThrows(CustomException.class, () -> {
            projectService.deleteProject(PROJECT_ID, AUTH0_ID);
        });

        assertEquals(ErrorType.UNAUTHORIZED, exception.getErrorType());
        verify(userRoleRepository, times(1)).findByAuth0IdAndProjectId(AUTH0_ID, PROJECT_ID);
        verify(projectRepository, never()).findById(anyString());
    }

    @Test
    @DisplayName("❌ 프로젝트 삭제 실패 - 프로젝트 없음")
    void testDeleteProject_ProjectNotFound() {
        when(userRoleRepository.findByAuth0IdAndProjectId(AUTH0_ID, PROJECT_ID))
                .thenReturn(Optional.empty());

        CustomException exception = assertThrows(CustomException.class, () -> {
            projectService.deleteProject(PROJECT_ID, AUTH0_ID);
        });

        assertEquals(ErrorType.USER_NOT_FOUND, exception.getErrorType());
        verify(userRoleRepository, times(1)).findByAuth0IdAndProjectId(AUTH0_ID, PROJECT_ID);
    }
}