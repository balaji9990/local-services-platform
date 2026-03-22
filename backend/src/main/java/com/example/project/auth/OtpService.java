package com.example.project.auth;

import com.example.project.common.enums.OtpType;
import com.example.project.common.exception.AppException;
import com.example.project.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpRepository otpRepository;
    private final NotificationService notificationService;

    // Generate and send OTP
    @Transactional
    public void generateAndSendOtp(String email, OtpType otpType) {

        // 1. Generate 6 digit OTP
        String otp = String.valueOf(100000 + new Random().nextInt(900000));

        // 2. Invalidate previous OTPs for same email and type
        otpRepository.deleteByEmailAndOtpType(email, otpType);

        // 3. Save new OTP
        OtpVerification otpVerification = OtpVerification.builder()
                .email(email)
                .otp(otp)
                .otpType(otpType)
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .isUsed(false)
                .build();

        otpRepository.save(otpVerification);

        // 4. Send OTP email
        String purpose = otpType == OtpType.REGISTRATION
                ? "Registration"
                : "Password Reset";

        notificationService.sendOtpEmail(email, otp, purpose);
    }

    // Verify OTP
    @Transactional
    public void verifyOtp(String email, String otp, OtpType otpType) {

        OtpVerification otpVerification = otpRepository
                .findTopByEmailAndOtpTypeAndIsUsedFalseOrderByCreatedAtDesc(email, otpType)
                .orElseThrow(() -> new AppException("OTP not found or already used",
                        HttpStatus.BAD_REQUEST));

        // Check OTP matches
        if (!otpVerification.getOtp().equals(otp)) {
            throw new AppException("Invalid OTP", HttpStatus.BAD_REQUEST);
        }

        // Check OTP not expired
        if (otpVerification.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new AppException("OTP has expired", HttpStatus.BAD_REQUEST);
        }

        // Mark OTP as used
        otpVerification.setUsed(true);
        otpRepository.save(otpVerification);
    }

    // Check if email is verified for registration
    public boolean isEmailVerified(String email) {
        return otpRepository
                .findTopByEmailAndOtpTypeAndIsUsedFalseOrderByCreatedAtDesc(
                        email, OtpType.REGISTRATION)
                .isEmpty();
    }
}