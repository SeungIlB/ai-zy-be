package com.elice.ai_zy.invite.controller;

import com.elice.ai_zy.invite.dto.ChangeRequestDto;
import com.elice.ai_zy.invite.dto.EmailRequestDto;
import com.elice.ai_zy.invite.service.InviteService;
import jakarta.mail.MessagingException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;

@RestController
@RequestMapping("/api/invite")
public class InviteController {

    private final InviteService inviteService;

    public InviteController(InviteService inviteService) {
        this.inviteService = inviteService;
    }

    @PostMapping("/send-email")
    public ResponseEntity<?> sendEmail(@RequestBody EmailRequestDto emailRequestDto)throws MessagingException, UnsupportedEncodingException {
        return ResponseEntity.ok(inviteService.sendEmail(emailRequestDto.getEmail(), emailRequestDto.getProjectId()));
    }

    @GetMapping("/{token}")
    public ResponseEntity<?> acceptRequest(@PathVariable String token){
        return ResponseEntity.ok(inviteService.acceptRequest(token));
    }

    @DeleteMapping("/delete-{projectId}")
    public ResponseEntity<?>  deleteMember(@PathVariable String projectId, @AuthenticationPrincipal Jwt jwt){
        return inviteService.deleteMember(projectId, jwt);
    }

    @PutMapping("/change-permissions")
    public ResponseEntity<?>  changePermissions(@AuthenticationPrincipal Jwt jwt, @RequestBody ChangeRequestDto changeRequestDto){
        return inviteService.updateRole(changeRequestDto, jwt);
    }
}
