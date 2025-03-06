package com.elice.ai_zy.invite.service.impl;

import ch.qos.logback.classic.Logger;
import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.invite.dto.ChangeRequestDto;
import com.elice.ai_zy.invite.service.InviteService;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.repository.ProjectRepository;
import com.elice.ai_zy.user.entity.Role;
import com.elice.ai_zy.user.entity.UserRole;
import com.elice.ai_zy.user.repository.UserRoleRepository;
import com.elice.ai_zy.user.service.impl.UserServiceImpl;
import io.jsonwebtoken.*;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
public class InviteServiceImpl implements InviteService {

    @Value("${jwt.secret-key}")
    private String secretKey;

    @Value("${jwt.expiration-time:86400000}") // 기본값 1일(밀리초)
    private long tokenExpirationTime;

    private final JavaMailSender emailSender;

    private final UserRoleRepository userRoleRepository;

    private final UserServiceImpl userService;

    private final ProjectRepository projectRepository;

    Logger log;

    @Autowired
    public InviteServiceImpl(JavaMailSender emailSender, UserRoleRepository userRoleRepository, UserServiceImpl userService, ProjectRepository projectRepository) {
        this.emailSender = emailSender;
        this.userRoleRepository = userRoleRepository;
        this.userService = userService;
        this.projectRepository = projectRepository;
    }

    @Async
    @Override
    public CompletableFuture<Void> sendEmailAsync(String email, String projectId) {
        final String cleanedEmail = email.trim().replaceAll("\\s+", "");

        return CompletableFuture.runAsync(() -> {
            try {
                String token = provideToken(cleanedEmail, projectId);
                MimeMessage emailForm = createEmailForm(cleanedEmail, token);
                emailSender.send(emailForm);
            } catch (MessagingException e) {
                log.error("이메일 메시지 생성 실패: {}", e.getMessage());
                throw new CustomException(ErrorType.EMAIL_NOT_MAKE);
            } catch (UnsupportedEncodingException e) {
                log.error("이메일 인코딩 실패: {}", e.getMessage());
                throw new CustomException(ErrorType.EMAIL_NOT_ENCODE);
            } catch (Exception e) {
                log.error("이메일 전송 실패: {}", e.getMessage());
                throw new CustomException(ErrorType.EMAIL_NOT_SEND);
            }
        });
    }

    public String provideToken(String email, String projectId) {
        try {
            Date now = new Date();
            Date expiration = new Date(now.getTime() + tokenExpirationTime);

            String token = Jwts.builder()
                    .setSubject(email)
                    .claim("projectId", projectId)
                    .setIssuedAt(now)
                    .setExpiration(expiration)
                    .signWith(SignatureAlgorithm.HS256, secretKey)
                    .compact();

            return token;
        } catch (Exception e) {
            throw new CustomException(ErrorType.TOKEN_NOT_BUILD);
        }
    }

    public MimeMessage createEmailForm(String email, String token) throws MessagingException, UnsupportedEncodingException {
        String setFrom = "testproject0218@gmail.com";
        String title = "귀하를 프로젝트에 초대합니다"; 
        String inviteLink = "http://34.22.99.12:8080/api/invitations/" + token;

        MimeMessage message = emailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "utf-8");

        helper.setTo(email); 
        helper.setSubject(title);
        helper.setFrom(new InternetAddress(setFrom, "AI-ZY 프로젝트 관리자", "utf-8")); // 보내는 사람 설정

        String htmlContent = "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;'>"
                + "<h1 style='color: #4a4a4a;'>프로젝트 초대</h1>"
                + "<p>귀하를 프로젝트에 초대합니다. 아래 링크를 클릭하여 초대를 수락해주세요:</p>"
                + "<a href='" + inviteLink + "' style='display: inline-block; padding: 10px 20px; "
                + "background-color: #007bff; color: white; text-decoration: none; "
                + "border-radius: 5px; margin: 15px 0;'>초대 수락하기</a>"
                + "<p>링크가 작동하지 않는 경우, 아래 URL을 브라우저에 복사하여 붙여넣으세요:</p>"
                + "<p>" + inviteLink + "</p>"
                + "<p>감사합니다.<br>AI-ZY 프로젝트 팀</p>"
                + "</div>";

        //html 사용을 진행을 한다는 코드
        helper.setText(htmlContent, true);

        return message;
    }

    @Override
    public ResponseEntity<?> acceptRequest(String token) {
        try {
        String email = getClaimFromToken(token, "sub", String.class);
        String projectId = getClaimFromToken(token, "projectId", String.class);

        User user = userService.findUserByEmail(email);

        if (user == null){
            throw new CustomException(ErrorType.NOT_SIGN_MEMBER);
        }

        Optional<UserRole> checkUserRole = userRoleRepository.findByAuth0IdAndProjectId(user.getId(), projectId);
        if (checkUserRole.isPresent()){
            throw new CustomException(ErrorType.ALREADY_JOIN_PROJECT);
        }

            UserRole userRole = new UserRole();
        
            Project project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new CustomException(ErrorType.PROJECT_NOT_FOUND));
            
            userRole.setProject(project);
            userRole.setAuth0Id(user.getId());
            userRole.setRole(Role.MEMBER);
            userRoleRepository.save(userRole);

            return ResponseEntity.ok("환영합니다");
        } catch (ExpiredJwtException e) {
            log.error("만료된 토큰: {}", e.getMessage());
            throw new CustomException(ErrorType.TOKEN_NOT_FOUND);
        } catch (UnsupportedJwtException | MalformedJwtException | SignatureException | IllegalArgumentException e) {
            log.error("유효하지 않은 토큰: {}", e.getMessage());
            throw new CustomException(ErrorType.TOKEN_INVALIDATION);
        }
    }

    //토큰 값을 통하여 프로젝트 아이디 및 유저이메일 찾기
    private <T> T getClaimFromToken(String token, String claimName, Class<T> claimType) {
        try {
            return Jwts.parser()
                    .setSigningKey(secretKey)
                    .parseClaimsJws(token)
                    .getBody()
                    .get(claimName, claimType);
        } catch (Exception e) {
            throw new CustomException(ErrorType.TOKEN_NOT_PARSE);
        }
    }

    @Transactional
    @Override
    public ResponseEntity<?> deleteMember(String projectId, Jwt jwt) {
        try {

        if (!projectRepository.existsById(projectId)) {
            throw new CustomException(ErrorType.PROJECT_NOT_FOUND);
        }

        int deletedCount = userRoleRepository.deleteByAuth0IdAndProjectId(jwt.getSubject(), projectId);

        if (deletedCount == 0) {
            throw new CustomException(ErrorType.REMOVE_NOT_MEMBER);
        }

        return ResponseEntity.ok("200");
        } catch (Exception e) {
            throw new CustomException(ErrorType.DELETE_NOT_MEMBER);
        }
    }

    @Override
    public ResponseEntity<?> updateRole(ChangeRequestDto changeRequestDto, Jwt jwt) {
    try {
        if (!projectRepository.existsById(changeRequestDto.getProjectId())) {
            throw new CustomException(ErrorType.PROJECT_NOT_FOUND);
        }

        UserRole oldPm = userRoleRepository.findByAuth0IdAndProjectId(jwt.getSubject(), changeRequestDto.getProjectId())
                .orElseThrow(() -> new CustomException(ErrorType.FOUND_NOT_PM));

        if (oldPm.getRole() != Role.MANAGER) {
            throw new CustomException(ErrorType.NOT_PM);
        }

        UserRole newPm = userRoleRepository.findByAuth0IdAndProjectId(userService.findUserByEmail(changeRequestDto.getEmail()).getId(), changeRequestDto.getProjectId())
                .orElseThrow(() -> new CustomException(ErrorType.FOUND_NOT_NEW_PM));

        oldPm.setRole(Role.MEMBER);
        newPm.setRole(Role.MANAGER);

        userRoleRepository.save(oldPm);
        userRoleRepository.save(newPm);

        return ResponseEntity.ok("권한이 성공적으로 위임되었습니다.");
        }catch (Exception e) {
            log.error("권한 위임 중 오류: {}", e.getMessage());
            throw new CustomException(ErrorType.UPDATE_NOT_ROLE);
        }
    }
}