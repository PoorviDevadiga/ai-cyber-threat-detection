package com.threatdetect.threat_detection.controller;

import com.threatdetect.threat_detection.dto.RegisterRequest;
import com.threatdetect.threat_detection.model.Role;
import com.threatdetect.threat_detection.model.User;
import com.threatdetect.threat_detection.repository.UserRepository;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            return ResponseEntity
                    .status(409)
                    .body("Username already taken");
        }

        String hashedPassword =
                passwordEncoder.encode(request.getPassword());

        User user = new User(
                request.getUsername(),
                hashedPassword,
                Role.USER
        );

        userRepository.save(user);

        return ResponseEntity
                .status(201)
                .body("User registered successfully");
    }
}