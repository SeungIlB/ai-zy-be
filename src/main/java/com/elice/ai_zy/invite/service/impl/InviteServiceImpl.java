package com.elice.ai_zy.invite.service.impl;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.invite.dto.ChangeRequestDto;
import com.elice.ai_zy.invite.service.InviteService;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.repository.ProjectRepository;
import com.elice.ai_zy.user.entity.Role;
import com.elice.ai_zy.user.entity.UserRole;
import com.elice.ai_zy.user.repository.UserRepository;
import com.elice.ai_zy.user.repository.UserRoleRepository;
import com.elice.ai_zy.user.service.UserService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.transaction.annotation.Transactional;

import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.util.Optional;

@Service
public class InviteServiceImpl implements InviteService {

    @Value("${jwt.secret-key}")
    private String secretKey;

    @Value("${jwt.expiration-time:86400000}") // 기본값 1일(밀리초)
    private long tokenExpirationTime;

    private final JavaMailSender emailSender;

    private final UserRoleRepository userRoleRepository;

    private final UserService userService;

    private final ProjectRepository projectRepository;

    @Autowired
    public InviteServiceImpl(JavaMailSender emailSender, UserRoleRepository userRoleRepository, UserService userService, ProjectRepository projectRepository) {
        this.emailSender = emailSender;
        this.userRoleRepository = userRoleRepository;
        this.userService = userService;
        this.projectRepository = projectRepository;
    }

    @Override
    public ResponseEntity<?> sendEmail(String email, String projectId) throws MessagingException, UnsupportedEncodingException {
        email = email.trim(); // 앞뒤 공백 제거
        email = email.replaceAll("\\s+", ""); // 모든 공백 제거
        String token = provideToken(email, projectId);
        MimeMessage emailForm = createEmailForm(email, token);
        emailSender.send(emailForm);
        return ResponseEntity.ok("Email successfully sent to " + email);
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
            e.printStackTrace();
            return null;
        }
    }

    public MimeMessage createEmailForm(String email, String token) throws MessagingException, UnsupportedEncodingException {
        String setFrom = "testproject0218@gmail.com";
        String title = "귀하를 프로젝트에 초대합니다"; 
        String inviteLink = "http://localhost:8080/api/invite/" + token; 

        MimeMessage message = emailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "utf-8");

        helper.setTo(email); 
        helper.setSubject(title);
        helper.setFrom(new InternetAddress(setFrom, "AI-ZY 프로젝트 관리자", "utf-8")); // 보내는 사람 설정

        // HTML 본문 설정 (링크 포함)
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
        try{

        String email = getEmailFromToken(token);
        String projectId = getProjectIdFromToken(token);

        User user = userService.findUserByEmail(email);

        if (user == null){
            return ResponseEntity.ok("해당 이메일은 가입이 되어있지 않은 메일입니다. 가입후에 다시 진행해 주세요");
        }
            UserRole userRole = new UserRole();
            Optional<Project> optionalProject = projectRepository.findById(projectId);
            Project project = optionalProject.get();
            userRole.setProject(project);
            userRole.setAuth0Id(user.getId());
            userRole.setRole(Role.MEMBER);
            userRoleRepository.save(userRole);
            return ResponseEntity.ok("환영합니다");
        }catch (Exception e) {
            return ResponseEntity.ok("해당 이메일은 가입이 되어있지 않은 메일입니다. 가입후에 다시 진행해 주세요");
        }
    }

    private String getEmailFromToken(String token) {
        return Jwts.parser()
                .setSigningKey(secretKey)  // 시크릿 키로 서명 검증
                .parseClaimsJws(token)
                .getBody()
                .getSubject();  // 토큰에서 이메일 정보 가져오기
    }

    private String getProjectIdFromToken(String token) {
        return Jwts.parser()
                .setSigningKey(secretKey)
                .parseClaimsJws(token)
                .getBody()
                .get("projectId", String.class);  // 토큰에서 프로젝트 ID 가져오기
    }

    @Transactional
    @Override
    public ResponseEntity<?> deleteMember(String projectId, Jwt jwt) {
        int deletedCount = userRoleRepository.deleteByAuth0IdAndProjectId(jwt.getSubject(), projectId);

        if (deletedCount == 0) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 유저를 삭제 하지 못하였습니다");
        }

        // 삭제 성공 시 OK 반환
        return ResponseEntity.status(HttpStatus.OK).body("성공적으로 삭제 하였습니다");
    }

    @Override
    public ResponseEntity<?> updateRole(ChangeRequestDto changeRequestDto, Jwt jwt) {
        Optional<UserRole> oldPmOpt = userRoleRepository.findByAuth0IdAndProjectId(jwt.getSubject(), changeRequestDto.getProjectId());
        if (oldPmOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("현재 PM을 찾을 수 없습니다.");
        }

        Optional<UserRole> newPmOpt = userRoleRepository.findByAuth0IdAndProjectId(userService.findUserByEmail(changeRequestDto.getEmail()).getId(), changeRequestDto.getProjectId());
        if (newPmOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("새로운 PM으로 지정할 사용자를 찾을 수 없습니다.");
        }

        UserRole oldPm = oldPmOpt.get();
        UserRole newPm = newPmOpt.get();

        oldPm.setRole(Role.MEMBER);
        newPm.setRole(Role.MANAGER);

        userRoleRepository.save(oldPm);
        userRoleRepository.save(newPm);

        return ResponseEntity.ok("권한이 성공적으로 위임되었습니다.");
    }
}