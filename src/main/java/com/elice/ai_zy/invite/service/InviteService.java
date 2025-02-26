package com.elice.ai_zy.invite.service;

import com.elice.ai_zy.invite.dto.ChangeRequestDto;
import jakarta.mail.MessagingException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.io.UnsupportedEncodingException;

public interface InviteService {
    ResponseEntity<?> sendEmail(String email, String projectId) throws MessagingException, UnsupportedEncodingException;
    ResponseEntity<?> acceptRequest(String token);
    ResponseEntity<?> deleteMember(String projectId, Jwt jwt);
    ResponseEntity<?> updateRole(ChangeRequestDto changeRequestDto, Jwt jwt);
}
