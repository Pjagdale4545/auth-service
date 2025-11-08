package com.example.auth_service.controller;

import com.example.auth_service.DTO.LoginRequest;
import com.example.auth_service.model.User;
import com.example.auth_service.repository.UserRepository;
import com.example.auth_service.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {  // 🟢 changed here
        String email = request.get("email");      // 🟢 extract email
        String password = request.get("password");// 🟢 extract password

        String token = authService.login(email, password);
        return ResponseEntity.ok(Collections.singletonMap("token", token));
    }


    @PostMapping("/register")
    public String register(@RequestBody User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return "User already exists!";
        }

        // ✅ Encrypt password before saving
        user.setPassword(authService.encodePassword(user.getPassword()));

        userRepository.save(user);
        return "User registered successfully!";
    }
}
