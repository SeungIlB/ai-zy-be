    package com.elice.ai_zy.user.controller;

    import com.elice.ai_zy.user.dto.UserRegistrationDto;
    //import com.elice.ai_zy.user.entity.User;
    import com.elice.ai_zy.user.service.UserService;
    import com.auth0.json.mgmt.users.User;
    import lombok.AllArgsConstructor;
    import org.springframework.http.ResponseEntity;
    import org.springframework.security.core.annotation.AuthenticationPrincipal;
    import org.springframework.security.oauth2.jwt.Jwt;
    import org.springframework.web.bind.annotation.GetMapping;
    import org.springframework.web.bind.annotation.PostMapping;
    import org.springframework.web.bind.annotation.RequestBody;
    import org.springframework.web.bind.annotation.RequestMapping;
    import org.springframework.web.bind.annotation.RestController;

    @RestController
    @RequestMapping("/api/users")
    @AllArgsConstructor
    public class UserController {

        private final UserService userService;

        private static final String AUTH0_EMAIL_CLAIM = "https://my-app.example.com/email";
    //
    //    @PostMapping("/login")
    //    public ResponseEntity<?> login(@AuthenticationPrincipal Jwt jwt) {
    //        // JWT에서 Auth0 user ID 추출
    //        String auth0Id = jwt.getSubject();
    //        User user = userService.getOrCreateUser(auth0Id);
    //        return ResponseEntity.ok(user);
    //    }

    //    @PostMapping("/api/public/register")
    //    public ResponseEntity<?> register(@RequestBody UserRegistrationDto registrationDto) {
    //        User newUser = userService.createUser(registrationDto);
    //        return ResponseEntity.ok(newUser);
    //    }

        @GetMapping("auth0Id")
        public ResponseEntity<User> getUserInfoByAuth0Id(@AuthenticationPrincipal Jwt jwt) {
            String auth0Id = jwt.getSubject();
            User user = userService.findUserByAuth0Id(auth0Id);
            return ResponseEntity.ok(user);
        }

        @GetMapping("email")
        public ResponseEntity<User> getUserInfoByEmail(@AuthenticationPrincipal Jwt jwt) {
            // 커스텀 클레임에서 이메일 추출
            String email = (String) jwt.getClaims().get(AUTH0_EMAIL_CLAIM);
            User user = userService.findUserByEmail(email);
            return ResponseEntity.ok(user);
        }
    }