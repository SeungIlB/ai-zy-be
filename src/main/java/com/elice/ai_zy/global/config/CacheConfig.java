package com.elice.ai_zy.global.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
public class CacheConfig {

    @Value("${cache.auth0Users.expireAfterWrite}")
    private Duration auth0UsersExpire;

    @Value("${cache.auth0Users.maximumSize}")
    private long auth0UsersMaxSize;

    @Value("${cache.auth0ManagementToken.expireAfterWrite}")
    private Duration tokenExpire;

    @Value("${cache.auth0ManagementToken.maximumSize}")
    private long tokenMaxSize;
/*
    @Value("${cache.project.expireAfterWrite}")
    private Duration projectExpire;

    @Value("${cache.project.maximumSize}")
    private long projectMaxSize;
*/

    @Bean
    public CacheManager cacheManager() {
        SimpleCacheManager cacheManager = new SimpleCacheManager();

        List<Cache> caches = new ArrayList<>();

        // Auth0 Users 캐시
        caches.add(new CaffeineCache("auth0Users",
            Caffeine.newBuilder()
                .expireAfterWrite(auth0UsersExpire)
                .maximumSize(auth0UsersMaxSize)
                .build()));

        // Management Token 캐시
        caches.add(new CaffeineCache("auth0ManagementToken",
            Caffeine.newBuilder()
                .expireAfterWrite(tokenExpire)
                .maximumSize(tokenMaxSize)
                .build()));
/*
        //프로젝트 캐시
        caches.add(new CaffeineCache("project",
                Caffeine.newBuilder()
                        .expireAfterWrite(projectExpire)
                        .maximumSize(projectMaxSize)
                        .build()));
*/
        cacheManager.setCaches(caches);
        return cacheManager;
    }
}