package com.example.project.provider;

import com.example.project.category.ServiceCategory;
import com.example.project.category.ServiceCategoryRepository;
import com.example.project.common.response.ApiResponse;
import com.example.project.provider.dto.ProviderProfileRequest;
import com.example.project.provider.dto.ProviderProfileResponse;
import com.example.project.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/provider")
@RequiredArgsConstructor
public class ProviderController {

    private final ProviderService providerService;
    private final ServiceCategoryRepository serviceCategoryRepository;

    // Create profile - only PROVIDER role
    @PostMapping("/profile")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponse<ProviderProfileResponse>> createProfile(
            @AuthenticationPrincipal User user,
            @RequestBody ProviderProfileRequest request) {

        ProviderProfileResponse response = providerService.createProfile(user.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile created successfully", response));
    }

    // Get own profile - only PROVIDER role
    @GetMapping("/profile")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponse<ProviderProfileResponse>> getProfile(
            @AuthenticationPrincipal User user) {

        ProviderProfileResponse response = providerService.getProfile(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Profile fetched successfully", response));
    }

    // Update profile - only PROVIDER role
    @PutMapping("/profile")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponse<ProviderProfileResponse>> updateProfile(
            @AuthenticationPrincipal User user,
            @RequestBody ProviderProfileRequest request) {

        ProviderProfileResponse response = providerService.updateProfile(user.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", response));
    }

    // Search providers - public access
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<ProviderProfileResponse>>> searchProviders(
            @RequestParam Long categoryId,
            @RequestParam String city) {

        List<ProviderProfileResponse> response = providerService.searchProviders(categoryId, city);
        return ResponseEntity.ok(ApiResponse.success("Providers fetched successfully", response));
    }

    // Get all active categories
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<ServiceCategory>>> getCategories() {
        List<ServiceCategory> categories = serviceCategoryRepository.findByIsActiveTrue();
        return ResponseEntity.ok(ApiResponse.success("Categories fetched", categories));
    }
}