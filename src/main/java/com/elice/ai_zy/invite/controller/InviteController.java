package com.elice.ai_zy.invite.controller;

import com.elice.ai_zy.invite.dto.ChangeRequestDto;
import com.elice.ai_zy.invite.dto.EmailRequestDto;
import com.elice.ai_zy.invite.service.InviteService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.result.view.RedirectView;

@RestController
@RequestMapping("/api/invitations")
public class InviteController {

    private final InviteService inviteService;

    public InviteController(InviteService inviteService) {
        this.inviteService = inviteService;
    }

    @PostMapping
    public ResponseEntity<?> sendEmail(@RequestBody @Valid EmailRequestDto emailRequestDto) {
        inviteService.sendEmailAsync(emailRequestDto.getEmail(), emailRequestDto.getProjectId());
        return ResponseEntity.ok().body("Invitation email sent successfully");
    }

    @GetMapping("/{token}")
    public ResponseEntity<?> acceptRequest(@PathVariable String token){
        return ResponseEntity.ok().body(inviteService.acceptRequest(token));
    }

    @DeleteMapping("/{projectId}/member")
    public ResponseEntity<?>  deleteMember(@PathVariable String projectId, @AuthenticationPrincipal Jwt jwt){
        return inviteService.deleteMember(projectId, jwt);
    }

    @PutMapping("/permissions/member")
    public ResponseEntity<?> changePermissions(@AuthenticationPrincipal Jwt jwt, @RequestBody @Valid ChangeRequestDto changeRequestDto){
        return inviteService.updateRole(changeRequestDto, jwt);
    }
}
