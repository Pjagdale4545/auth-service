package com.example.auth_service.controller;

import com.example.auth_service.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class GoogleAuthController {

    private final AuthService authService;

    @GetMapping("/google/success")
    public Map<String, String> success(@AuthenticationPrincipal OAuth2User user) {
        if (user == null) {
            return Map.of("error", "No user info available");
        }

        String email = user.getAttribute("email");
        String name = user.getAttribute("name");

        // generate JWT token using your existing AuthService
        Map<String, String> tokenResponse = authService.generateTokenForGoogleUser(email, name);

        return Map.of(
                "message", "Login successful with Google",
                "email", email,
                "token", tokenResponse.get("token")
        );
    }
}
