package com.example.auth_service.google.service;

import com.example.auth_service.model.User;
import com.example.auth_service.repository.UserRepository;
import com.example.auth_service.config.JwtUtil;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.util.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Optional;

@Service
public class GoogleAuthService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @Value("${google.clientId:}")
    private String googleClientId;

    public GoogleAuthService(UserRepository userRepository, JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Verify the given idToken with Google's tokeninfo endpoint.
     * If successful, ensure a user exists in the database and return a JWT map.
     */
    public Map<String, String> verifyAndLogin(String idToken) {
        if (!StringUtils.hasText(idToken)) {
            throw new IllegalArgumentException("idToken is required");
        }

        String url = "https://oauth2.googleapis.com/tokeninfo?id_token=" + idToken;
        Map<String, String> resp = restTemplate.getForObject(url, Map.class);
        if (resp == null || resp.get("email") == null) {
            throw new IllegalArgumentException("Invalid ID token");
        }

        // Optional: validate audience (client id) if configured
        if (googleClientId != null && !googleClientId.isEmpty()) {
            String aud = resp.get("aud");
            if (aud == null || !aud.equals(googleClientId)) {
                throw new IllegalArgumentException("ID token audience does not match");
            }
        }

        String email = resp.get("email");
        String name = resp.get("name");
        String picture = resp.get("picture");
        String emailVerified = resp.get("email_verified"); // "true" or "false"

        // find or create user
        Optional<User> optionalUser = userRepository.findByEmail(email);
        User user = optionalUser.orElseGet(() -> {
            User u = new User();
            u.setEmail(email);
            u.setName(name != null ? name : email);
            u.setPictureUrl(picture);
            // mark as google user with dummy password
            u.setPassword(passwordEncoder.encode("GOOGLE_USER"));
            return userRepository.save(u);
        });

        String token = jwtUtil.generateToken(user.getEmail());
        return Map.of("token", token);
    }
}
