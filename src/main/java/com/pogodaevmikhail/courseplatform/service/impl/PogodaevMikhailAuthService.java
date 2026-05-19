package com.pogodaevmikhail.courseplatform.service.impl;

import com.pogodaevmikhail.courseplatform.dto.request.PogodaevMikhailLoginRequest;
import com.pogodaevmikhail.courseplatform.dto.request.PogodaevMikhailRegisterRequest;
import com.pogodaevmikhail.courseplatform.dto.response.PogodaevMikhailAuthResponse;
import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailUser;
import com.pogodaevmikhail.courseplatform.exception.PogodaevMikhailBadRequestException;
import com.pogodaevmikhail.courseplatform.repository.PogodaevMikhailUserRepository;
import com.pogodaevmikhail.courseplatform.security.jwt.PogodaevMikhailJwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PogodaevMikhailAuthService {

    private final PogodaevMikhailUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PogodaevMikhailJwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final PogodaevMikhailEmailService emailService;

    public PogodaevMikhailAuthResponse register(PogodaevMikhailRegisterRequest request) {
        log.info("Registering new user: {}", request.getUsername());

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new PogodaevMikhailBadRequestException("Username already taken: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new PogodaevMikhailBadRequestException("Email already in use: " + request.getEmail());
        }

        PogodaevMikhailUser.Role role = PogodaevMikhailUser.Role.ROLE_STUDENT;
        if ("INSTRUCTOR".equalsIgnoreCase(request.getRole())) {
            role = PogodaevMikhailUser.Role.ROLE_INSTRUCTOR;
        }

        PogodaevMikhailUser user = PogodaevMikhailUser.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(role)
                .build();

        userRepository.save(user);
        log.info("User registered successfully: {}", user.getUsername());

        // Async welcome email
        emailService.sendWelcomeEmail(user.getEmail(), user.getUsername());

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String token = jwtUtil.generateToken(userDetails);

        return PogodaevMikhailAuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

    public PogodaevMikhailAuthResponse login(PogodaevMikhailLoginRequest request) {
        log.info("Login attempt for user: {}", request.getUsername());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        PogodaevMikhailUser user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new PogodaevMikhailBadRequestException("User not found"));

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String token = jwtUtil.generateToken(userDetails);

        log.info("User logged in successfully: {}", user.getUsername());

        return PogodaevMikhailAuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }
}
