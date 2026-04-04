package com.finance.finance_dashboard.controller;


import com.finance.finance_dashboard.model.dto.ApiResponse;
import com.finance.finance_dashboard.model.dto.JwtAuthResponse;
import com.finance.finance_dashboard.model.dto.LoginDto;
import com.finance.finance_dashboard.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Authentication endpoints")
@Slf4j
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Login with email and password to get JWT token")
    public ResponseEntity<ApiResponse<JwtAuthResponse>> login(@Valid @RequestBody LoginDto loginDto) {
        log.info("Login request for email: {}", loginDto.getEmail());
        JwtAuthResponse response = userService.login(loginDto);
        return ResponseEntity.ok(new ApiResponse<>(true, "Login successful", response));
    }
}
