package com.yx.cafe.controller;

import com.yx.cafe.dto.request.EmployeeRegisterRequest;
import com.yx.cafe.dto.request.LoginRequest;
import com.yx.cafe.dto.request.RegisterRequest;
import com.yx.cafe.dto.response.LoginResponse;
import com.yx.cafe.dto.response.SuccessResponse;
import com.yx.cafe.dto.response.TokenValidationResponse;
import com.yx.cafe.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/validate")
    public ResponseEntity<TokenValidationResponse> validateToken(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return ResponseEntity.ok(authService.validateToken(authHeader));
    }

    @PostMapping("/register")
    public ResponseEntity<SuccessResponse> registerUser(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/register/employee")
    public ResponseEntity<SuccessResponse> registerEmployee(@Valid @RequestBody EmployeeRegisterRequest request) {
        return ResponseEntity.ok(authService.registerEmployee(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
