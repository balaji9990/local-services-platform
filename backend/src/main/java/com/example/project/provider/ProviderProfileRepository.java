package com.example.project.provider;

import com.example.project.common.enums.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProviderProfileRepository extends JpaRepository<ProviderProfile, Long> {
    Optional<ProviderProfile> findByUserId(Long userId);
    List<ProviderProfile> findByVerificationStatus(VerificationStatus status);
    List<ProviderProfile> findByCategoryIdAndVerificationStatusAndCity(
            Long categoryId,
            VerificationStatus status,
            String city
    );
    boolean existsByUserId(Long userId);
}
