package com.example.project.admin;

import com.example.project.admin.dto.*;
import com.example.project.booking.dto.BookingResponse;
import com.example.project.category.ServiceCategory;
import com.example.project.common.enums.BookingStatus;
import com.example.project.common.response.ApiResponse;
import com.example.project.payment.Payment;
import com.example.project.provider.dto.ProviderProfileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    // Get all pending providers
    @GetMapping("/providers/pending")
    public ResponseEntity<ApiResponse<List<ProviderProfileResponse>>> getPendingProviders() {
        List<ProviderProfileResponse> response = adminService.getPendingProviders();
        return ResponseEntity.ok(ApiResponse.success("Pending providers fetched", response));
    }

    // Get all providers
    @GetMapping("/providers/all")
    public ResponseEntity<ApiResponse<List<ProviderProfileResponse>>> getAllProviders() {
        List<ProviderProfileResponse> response = adminService.getAllProviders();
        return ResponseEntity.ok(ApiResponse.success("All providers fetched", response));
    }

    // Get single provider
    @GetMapping("/providers/{id}")
    public ResponseEntity<ApiResponse<ProviderProfileResponse>> getProviderById(
            @PathVariable Long id) {
        ProviderProfileResponse response = adminService.getProviderById(id);
        return ResponseEntity.ok(ApiResponse.success("Provider fetched", response));
    }

    // Approve or reject provider
    @PutMapping("/providers/{id}/verify")
    public ResponseEntity<ApiResponse<ProviderProfileResponse>> verifyProvider(
            @PathVariable Long id,
            @RequestBody VerificationRequest request) {
        ProviderProfileResponse response = adminService.verifyProvider(id, request);
        return ResponseEntity.ok(ApiResponse.success("Provider verification updated", response));
    }

    // View all bookings
    @GetMapping("/bookings/all")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getAllBookings() {
        List<BookingResponse> response = adminService.getAllBookings();
        return ResponseEntity.ok(ApiResponse.success("All bookings fetched", response));
    }

    // View bookings by status
    @GetMapping("/bookings/status/{status}")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getBookingsByStatus(
            @PathVariable String status) {
        BookingStatus bookingStatus = BookingStatus.valueOf(status.toUpperCase());
        List<BookingResponse> response = adminService.getBookingsByStatus(bookingStatus);
        return ResponseEntity.ok(ApiResponse.success("Bookings fetched", response));
    }

    // View all payments
    @GetMapping("/payments/all")
    public ResponseEntity<ApiResponse<List<Payment>>> getAllPayments() {
        List<Payment> response = adminService.getAllPayments();
        return ResponseEntity.ok(ApiResponse.success("All payments fetched", response));
    }

    // Platform earnings report
    @GetMapping("/earnings")
    public ResponseEntity<ApiResponse<PlatformEarningsResponse>> getPlatformEarnings() {
        PlatformEarningsResponse response = adminService.getPlatformEarnings();
        return ResponseEntity.ok(ApiResponse.success("Earnings fetched", response));
    }

    // Suspend user
    @PutMapping("/users/{id}/suspend")
    public ResponseEntity<ApiResponse<Void>> suspendUser(@PathVariable Long id) {
        adminService.suspendUser(id);
        return ResponseEntity.ok(ApiResponse.success("User suspended", null));
    }

    // Activate user
    @PutMapping("/users/{id}/activate")
    public ResponseEntity<ApiResponse<Void>> activateUser(@PathVariable Long id) {
        adminService.activateUser(id);
        return ResponseEntity.ok(ApiResponse.success("User activated", null));
    }

    // Add service category
    @PostMapping("/categories")
    public ResponseEntity<ApiResponse<ServiceCategory>> addCategory(
            @RequestBody CategoryRequest request) {
        ServiceCategory response = adminService.addCategory(
                request.getName(),
                request.getDescription()
        );
        return ResponseEntity.ok(ApiResponse.success("Category added", response));
    }

    // Deactivate category
    @PutMapping("/categories/{id}/deactivate")
    public ResponseEntity<ApiResponse<Void>> deactivateCategory(@PathVariable Long id) {
        adminService.deactivateCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Category deactivated", null));
    }
}