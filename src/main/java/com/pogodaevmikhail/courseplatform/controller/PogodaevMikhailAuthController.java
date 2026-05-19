package com.pogodaevmikhail.courseplatform.controller;

import com.pogodaevmikhail.courseplatform.dto.request.PogodaevMikhailLoginRequest;
import com.pogodaevmikhail.courseplatform.dto.request.PogodaevMikhailRegisterRequest;
import com.pogodaevmikhail.courseplatform.dto.response.PogodaevMikhailAuthResponse;
import com.pogodaevmikhail.courseplatform.service.impl.PogodaevMikhailAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Register and login endpoints")
public class PogodaevMikhailAuthController {

    private final PogodaevMikhailAuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<PogodaevMikhailAuthResponse> register(@Valid @RequestBody PogodaevMikhailRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Login and get JWT token")
    public ResponseEntity<PogodaevMikhailAuthResponse> login(@Valid @RequestBody PogodaevMikhailLoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
