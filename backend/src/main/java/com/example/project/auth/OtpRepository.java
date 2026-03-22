package com.example.project.auth;

import com.example.project.common.enums.OtpType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OtpRepository extends JpaRepository<OtpVerification, Long> {

    Optional<OtpVerification> findTopByEmailAndOtpTypeAndIsUsedFalseOrderByCreatedAtDesc(
            String email, OtpType otpType);

    boolean existsByEmailAndOtpTypeAndIsUsedTrue(
            String email, OtpType otpType);

    void deleteByEmailAndOtpType(String email, OtpType otpType);

    void deleteByEmail(String email);
}