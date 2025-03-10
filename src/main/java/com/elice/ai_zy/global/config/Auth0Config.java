package com.elice.ai_zy.global.config;

import com.auth0.client.auth.AuthAPI;
import com.auth0.client.mgmt.ManagementAPI;
import com.auth0.exception.Auth0Exception;
import com.auth0.json.auth.TokenHolder;
import com.auth0.net.TokenRequest;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
@Slf4j
public class Auth0Config {
    @Value("${auth0.management.domain}")
    private String domain;

    @Value("${auth0.management.client-id}")
    private String clientId;

    @Value("${auth0.management.client-secret}")
    private String clientSecret;

    private String currentToken;
    private volatile ManagementAPI managementAPI;

    @PostConstruct
    public void init() {
        refreshToken(); // 초기 토큰 생성
    }

    public ManagementAPI getManagementAPI() {
        return managementAPI;
    }

    @Scheduled(fixedRateString = "${auth0.management.token.refresh-interval-ms:43200000}")
    public void scheduleTokenRefresh() {
        log.info("Scheduled token refresh triggered");
        refreshToken();
    }

    private void refreshToken() {
        try {
            log.info("Refreshing Auth0 Management API token");
            AuthAPI authAPI = new AuthAPI(domain, clientId, clientSecret);
            TokenRequest request = authAPI.requestToken("https://" + domain + "/api/v2/");
            TokenHolder holder = request.execute().getBody();
            currentToken = holder.getAccessToken();
            managementAPI = ManagementAPI.newBuilder(domain, currentToken).build();
            log.info("Auth0 Management API token refreshed successfully");
        } catch (Auth0Exception e) {
            log.error("Failed to refresh Auth0 Management API token", e);
            throw new CustomException(ErrorType.AUTH0_TOKEN_REFRESH_ERROR);
        }
    }
}