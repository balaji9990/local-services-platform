package com.example.project.auth;

import com.example.project.auth.dto.*;
import com.example.project.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(ApiResponse.success("Registered successfully", response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }



    // Send OTP for registration
    @PostMapping("/send-otp/registration")
    public ResponseEntity<ApiResponse<Void>> sendRegistrationOtp(
            @RequestParam String email) {
        authService.sendRegistrationOtp(email);
        return ResponseEntity.ok(ApiResponse.success("OTP sent to email", null));
    }

    // Send OTP for password reset
    @PostMapping("/send-otp/forgot-password")
    public ResponseEntity<ApiResponse<Void>> sendForgotPasswordOtp(
            @RequestParam String email) {
        authService.sendPasswordResetOtp(email);
        return ResponseEntity.ok(ApiResponse.success("OTP sent to email", null));
    }

    // Verify OTP
    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<Void>> verifyOtp(
            @RequestBody OtpRequest request) {
        authService.verifyOtp(request.getEmail(), request.getOtp(), request.getOtpType());
        return ResponseEntity.ok(ApiResponse.success("OTP verified successfully", null));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(
                request.getEmail(),
                request.getNewPassword()
        );
        return ResponseEntity.ok(ApiResponse.success("Password reset successfully", null));
    }


}


