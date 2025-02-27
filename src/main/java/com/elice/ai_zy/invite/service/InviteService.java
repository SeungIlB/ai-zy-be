package com.elice.ai_zy.invite.service;

import com.elice.ai_zy.invite.dto.ChangeRequestDto;
import jakarta.mail.MessagingException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.io.UnsupportedEncodingException;
import java.util.concurrent.CompletableFuture;

public interface InviteService {
    ResponseEntity<?> sendEmail(String email, String projectId) throws MessagingException, UnsupportedEncodingException;
    CompletableFuture<Void> sendEmailAsync(String email, String projectId);
    ResponseEntity<?> acceptRequest(String token);
    ResponseEntity<?> deleteMember(String projectId, Jwt jwt);
    ResponseEntity<?> updateRole(ChangeRequestDto changeRequestDto, Jwt jwt);
}
