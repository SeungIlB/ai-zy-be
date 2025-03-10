package com.elice.ai_zy.user;

import com.auth0.client.mgmt.ManagementAPI;
import com.auth0.client.mgmt.UsersEntity;
import com.auth0.client.mgmt.filter.UserFilter;
import com.auth0.exception.Auth0Exception;
import com.auth0.json.mgmt.users.User;
import com.auth0.json.mgmt.users.UsersPage;
import com.auth0.net.Request;
import com.auth0.net.Response;
import com.elice.ai_zy.global.config.Auth0Config;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.user.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private ManagementAPI managementAPI;

    @Mock
    private UsersEntity usersEntity;

    @Mock
    private Request<User> userRequest;

    @Mock
    private Request<UsersPage> usersPageRequest;

    @Mock
    private Auth0Config auth0Config;

    @InjectMocks
    private UserServiceImpl userService;

    private final String TEST_AUTH0_ID = "auth0|123456789";
    private final String TEST_EMAIL = "test@example.com";
    private final String TEST_NAME = "Test User";

    @BeforeEach
    void setUp() {
        // Auth0Config 모킹: getManagementAPI()가 호출되면 managementAPI를 반환하도록 설정
        when(auth0Config.getManagementAPI()).thenReturn(managementAPI);

        // managementAPI.users()가 호출되면 usersEntity를 반환하도록 설정
        when(managementAPI.users()).thenReturn(usersEntity);
    }

    @Test
    @DisplayName("Auth0 ID로 사용자를 성공적으로 찾는 경우")
    void findUserByAuth0Id_Success() throws Auth0Exception {
        // Given
        User mockUser = new User();
        mockUser.setId(TEST_AUTH0_ID);
        mockUser.setEmail(TEST_EMAIL);
        mockUser.setName(TEST_NAME);

        // 1. usersEntity.get()이 호출되면 userRequest를 반환하도록 설정
        when(usersEntity.get(anyString(), any())).thenReturn(userRequest);

        // 2. userRequest.execute()가 호출되면 mockResponse를 반환하도록 설정
        Response<User> mockResponse = mock(Response.class);
        when(userRequest.execute()).thenReturn(mockResponse);

        // 3. mockResponse.getBody()가 호출되면 mockUser를 반환하도록 설정
        when(mockResponse.getBody()).thenReturn(mockUser);

        // When
        User result = userService.findUserByAuth0Id(TEST_AUTH0_ID);

        // Then
        assertNotNull(result);
        assertEquals(TEST_AUTH0_ID, result.getId());
        assertEquals(TEST_EMAIL, result.getEmail());
        assertEquals(TEST_NAME, result.getName());
        verify(usersEntity, times(1)).get(TEST_AUTH0_ID, null);
    }

    @Test
    @DisplayName("존재하지 않는 Auth0 ID로 사용자를 찾을 때 예외 발생")
    void findUserByAuth0Id_UserNotFound() throws Auth0Exception {
        // 1. usersEntity.get()이 호출되면 userRequest를 반환하도록 설정
        when(usersEntity.get(anyString(), any())).thenReturn(userRequest);

        // 2. userRequest.execute()가 호출되면 mockResponse를 반환하도록 설정
        Response<User> mockResponse = mock(Response.class);
        when(userRequest.execute()).thenReturn(mockResponse);

        // 3. mockResponse.getBody()가 호출되면 null을 반환하도록 설정
        when(mockResponse.getBody()).thenReturn(null);

        // When & Then
        CustomException exception = assertThrows(CustomException.class, () ->
            userService.findUserByAuth0Id(TEST_AUTH0_ID)
        );
        assertEquals(ErrorType.USER_NOT_FOUND, exception.getErrorType());
        verify(usersEntity, times(1)).get(TEST_AUTH0_ID, null);
    }

    @Test
    @DisplayName("Auth0 API 오류 발생 시 예외 처리")
    void findUserByAuth0Id_Auth0ApiError() throws Auth0Exception {
        // Given
        when(usersEntity.get(anyString(), any())).thenReturn(userRequest);
        when(userRequest.execute()).thenThrow(new Auth0Exception("Auth0 API Error"));

        // When & Then
        CustomException exception = assertThrows(CustomException.class, () ->
            userService.findUserByAuth0Id(TEST_AUTH0_ID)
        );
        assertEquals(ErrorType.AUTH0_API_ERROR, exception.getErrorType());
        verify(usersEntity, times(1)).get(TEST_AUTH0_ID, null);
    }

    @Test
    @DisplayName("이메일로 사용자를 성공적으로 찾는 경우")
    void findUserByEmail_Success() throws Auth0Exception {
        // Given
        User mockUser = new User();
        mockUser.setId(TEST_AUTH0_ID);
        mockUser.setEmail(TEST_EMAIL);
        mockUser.setName(TEST_NAME);

        List<User> userList = Collections.singletonList(mockUser);

        // 1. usersEntity.list()가 호출되면 usersPageRequest를 반환하도록 설정
        when(usersEntity.list(any(UserFilter.class))).thenReturn(usersPageRequest);

        // 2. usersPageRequest.execute()가 호출되면 mockResponse를 반환하도록 설정
        Response<UsersPage> mockResponse = mock(Response.class);
        when(usersPageRequest.execute()).thenReturn(mockResponse);

        // 3. UsersPage 모킹 및 mockResponse.getBody()가 mockUsersPage를 반환하도록 설정
        UsersPage mockUsersPage = mock(UsersPage.class);
        when(mockResponse.getBody()).thenReturn(mockUsersPage);

        // 4. mockUsersPage.getItems()가 userList를 반환하도록 설정
        when(mockUsersPage.getItems()).thenReturn(userList);

        // When
        User result = userService.findUserByEmail(TEST_EMAIL);

        // Then
        assertNotNull(result);
        assertEquals(TEST_AUTH0_ID, result.getId());
        assertEquals(TEST_EMAIL, result.getEmail());
        assertEquals(TEST_NAME, result.getName());
        verify(usersEntity, times(1)).list(any(UserFilter.class));
    }

    @Test
    @DisplayName("존재하지 않는 이메일로 사용자를 찾을 때 예외 발생")
    void findUserByEmail_UserNotFound() throws Auth0Exception {
        // Given
        // 1. usersEntity.list()가 호출되면 usersPageRequest를 반환하도록 설정
        when(usersEntity.list(any(UserFilter.class))).thenReturn(usersPageRequest);

        // 2. usersPageRequest.execute()가 호출되면 mockResponse를 반환하도록 설정
        Response<UsersPage> mockResponse = mock(Response.class);
        when(usersPageRequest.execute()).thenReturn(mockResponse);

        // 3. UsersPage 모킹 및 mockResponse.getBody()가 mockEmptyPage를 반환하도록 설정
        UsersPage mockEmptyPage = mock(UsersPage.class);
        when(mockResponse.getBody()).thenReturn(mockEmptyPage);

        // 4. mockEmptyPage.getItems()가 빈 리스트를 반환하도록 설정
        when(mockEmptyPage.getItems()).thenReturn(new ArrayList<>());

        // When & Then
        CustomException exception = assertThrows(CustomException.class, () ->
            userService.findUserByEmail(TEST_EMAIL)
        );
        assertEquals(ErrorType.USER_NOT_FOUND, exception.getErrorType());
        verify(usersEntity, times(1)).list(any(UserFilter.class));
    }

    @Test
    @DisplayName("이메일 조회 시 Auth0 API 오류 발생 시 예외 처리")
    void findUserByEmail_Auth0ApiError() throws Auth0Exception {
        // Given
        when(usersEntity.list(any(UserFilter.class))).thenReturn(usersPageRequest);
        when(usersPageRequest.execute()).thenThrow(new Auth0Exception("Auth0 API Error"));

        // When & Then
        CustomException exception = assertThrows(CustomException.class, () ->
            userService.findUserByEmail(TEST_EMAIL)
        );
        assertEquals(ErrorType.AUTH0_API_ERROR, exception.getErrorType());
        verify(usersEntity, times(1)).list(any(UserFilter.class));
    }
}