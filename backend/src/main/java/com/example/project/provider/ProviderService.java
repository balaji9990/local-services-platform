package com.example.project.provider;

import com.example.project.category.ServiceCategory;
import com.example.project.category.ServiceCategoryRepository;
import com.example.project.common.enums.VerificationStatus;
import com.example.project.common.exception.AppException;
import com.example.project.provider.dto.ProviderProfileRequest;
import com.example.project.provider.dto.ProviderProfileResponse;
import com.example.project.user.User;
import com.example.project.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProviderService {

    private final ProviderProfileRepository providerProfileRepository;
    private final UserRepository userRepository;
    private final ServiceCategoryRepository serviceCategoryRepository;

    // Create provider profile
    public ProviderProfileResponse createProfile(Long userId, ProviderProfileRequest request) {

        // 1. Check profile already exists
        if (providerProfileRepository.existsByUserId(userId)) {
            throw new AppException("Profile already exists", HttpStatus.BAD_REQUEST);
        }

        // 2. Get user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

        // 3. Get category
        ServiceCategory category = serviceCategoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new AppException("Category not found", HttpStatus.NOT_FOUND));

        // 4. Build and save profile
        ProviderProfile profile = ProviderProfile.builder()
                .user(user)
                .category(category)
                .experienceYears(request.getExperienceYears())
                .hourlyRate(request.getHourlyRate())
                .description(request.getDescription())
                .city(request.getCity())
                .area(request.getArea())
                .pincode(request.getPincode())
                .documentUrl(request.getDocumentUrl())
                .verificationStatus(VerificationStatus.PENDING)
                .averageRating(0.0)
                .totalJobsDone(0)
                .build();

        providerProfileRepository.save(profile);

        return mapToResponse(profile);
    }

    // Get own profile
    public ProviderProfileResponse getProfile(Long userId) {
        ProviderProfile profile = providerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException("Profile not found", HttpStatus.NOT_FOUND));
        return mapToResponse(profile);
    }

    // Update profile
    public ProviderProfileResponse updateProfile(Long userId, ProviderProfileRequest request) {
        ProviderProfile profile = providerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException("Profile not found", HttpStatus.NOT_FOUND));

        ServiceCategory category = serviceCategoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new AppException("Category not found", HttpStatus.NOT_FOUND));

        profile.setCategory(category);
        profile.setExperienceYears(request.getExperienceYears());
        profile.setHourlyRate(request.getHourlyRate());
        profile.setDescription(request.getDescription());
        profile.setCity(request.getCity());
        profile.setArea(request.getArea());
        profile.setPincode(request.getPincode());
        profile.setDocumentUrl(request.getDocumentUrl());

        providerProfileRepository.save(profile);

        return mapToResponse(profile);
    }

    // Search providers by category and city
    public java.util.List<ProviderProfileResponse> searchProviders(Long categoryId, String city) {
        return providerProfileRepository
                .findByCategoryIdAndVerificationStatusAndCity(
                        categoryId,
                        VerificationStatus.APPROVED,
                        city)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Map entity to response DTO
    private ProviderProfileResponse mapToResponse(ProviderProfile profile) {
        return new ProviderProfileResponse(
                profile.getId(),
                profile.getUser().getName(),
                profile.getUser().getEmail(),
                profile.getUser().getPhone(),
                profile.getCategory().getId(),
                profile.getCategory().getName(),
                profile.getExperienceYears(),
                profile.getHourlyRate(),
                profile.getDescription(),
                profile.getCity(),
                profile.getArea(),
                profile.getPincode(),
                profile.getVerificationStatus().name(),
                profile.getAverageRating(),
                profile.getTotalJobsDone()
        );
    }
}