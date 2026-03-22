package com.example.project.auth;

import com.example.project.auth.dto.*;
import com.example.project.auth.security.JwtUtil;
import com.example.project.common.enums.OtpType;
import com.example.project.common.enums.Role;
import com.example.project.common.exception.AppException;
import com.example.project.notification.NotificationService;
import com.example.project.user.User;
import com.example.project.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final NotificationService notificationService;
    private final OtpService otpService;
    private final OtpRepository otpRepository;

    public AuthResponse register(RegisterRequest request) {

        // Check email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AppException("Email already registered", HttpStatus.BAD_REQUEST);
        }

        // Block admin registration
        if (request.getRole().equalsIgnoreCase("ADMIN")) {
            throw new AppException("Cannot register as admin", HttpStatus.FORBIDDEN);
        }

        // Check OTP was verified
        if (!otpRepository.existsByEmailAndOtpTypeAndIsUsedTrue(
                request.getEmail(), OtpType.REGISTRATION)) {
            throw new AppException("Please verify your email with OTP first",
                    HttpStatus.BAD_REQUEST);
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.valueOf(request.getRole().toUpperCase()))
                .build();

        userRepository.save(user);

        notificationService.sendWelcomeEmail(user.getEmail(), user.getName());

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        return new AuthResponse(token, user.getRole().name(), user.getName());
    }

    public AuthResponse login(LoginRequest request) {

        // 1. Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException("Invalid email or password", HttpStatus.UNAUTHORIZED));

        // 2. Check password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AppException("Invalid email or password", HttpStatus.UNAUTHORIZED);
        }

        // 3. Generate token and return
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        return new AuthResponse(token, user.getRole().name(), user.getName());
    }

    // Send OTP for registration
    public void sendRegistrationOtp(String email) {

        // Check email not already registered
        if (userRepository.existsByEmail(email)) {
            throw new AppException("Email already registered", HttpStatus.BAD_REQUEST);
        }

        otpService.generateAndSendOtp(email, OtpType.REGISTRATION);
    }

    // Send OTP for password reset
    public void sendPasswordResetOtp(String email) {

        // Check email exists
        if (!userRepository.existsByEmail(email)) {
            throw new AppException("Email not found", HttpStatus.NOT_FOUND);
        }

        otpService.generateAndSendOtp(email, OtpType.PASSWORD_RESET);
    }

    // Verify OTP
    public void verifyOtp(String email, String otp, String otpType) {
        OtpType type = OtpType.valueOf(otpType.toUpperCase());
        otpService.verifyOtp(email, otp, type);
    }

    // Reset password - OTP already verified in previous step
    public void resetPassword(String email, String newPassword) {

        // Check OTP was verified
        if (!otpRepository.existsByEmailAndOtpTypeAndIsUsedTrue(
                email, OtpType.PASSWORD_RESET)) {
            throw new AppException("Please verify OTP first", HttpStatus.BAD_REQUEST);
        }

        // Get user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

        // Update password
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}