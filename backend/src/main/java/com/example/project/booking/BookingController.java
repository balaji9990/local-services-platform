package com.example.project.booking;

import com.example.project.booking.dto.*;
import com.example.project.common.response.ApiResponse;
import com.example.project.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    // Customer creates booking
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
            @AuthenticationPrincipal User user,
            @RequestBody BookingRequest request) {



        BookingResponse response = bookingService.createBooking(user.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Booking created successfully", response));
    }

    // Customer directly requests specific provider
    @PostMapping("/direct-request")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<BookingResponse>> directRequest(
            @AuthenticationPrincipal User user,
            @RequestBody DirectRequestDTO request) {
        BookingResponse response = bookingService.directRequest(user.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Direct request sent to provider", response));
    }

    // Provider accepts booking
    @PutMapping("/{id}/accept")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponse<BookingResponse>> acceptBooking(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        BookingResponse response = bookingService.acceptBooking(user.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Booking accepted", response));
    }

    // Provider starts job
    @PutMapping("/{id}/start")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponse<BookingResponse>> startJob(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        BookingResponse response = bookingService.startJob(user.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Job started", response));
    }

    // Customer marks work done
    @PutMapping("/{id}/complete")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<BookingResponse>> completeBooking(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        BookingResponse response = bookingService.completeBooking(user.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Booking completed", response));
    }

    // Customer puts booking on hold
    @PutMapping("/{id}/hold/customer")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<BookingResponse>> holdByCustomer(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestBody HoldRequest request) {
        BookingResponse response = bookingService.holdBooking(user.getId(), id, request, true);
        return ResponseEntity.ok(ApiResponse.success("Booking put on hold", response));
    }

    // Provider puts booking on hold
    @PutMapping("/{id}/hold/provider")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponse<BookingResponse>> holdByProvider(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestBody HoldRequest request) {
        BookingResponse response = bookingService.holdBooking(user.getId(), id, request, false);
        return ResponseEntity.ok(ApiResponse.success("Booking put on hold", response));
    }

    // Customer resumes booking
    @PutMapping("/{id}/resume/customer")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<BookingResponse>> resumeByCustomer(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        BookingResponse response = bookingService.resumeBooking(user.getId(), id, true);
        return ResponseEntity.ok(ApiResponse.success("Booking resumed", response));
    }

    // Provider resumes booking
    @PutMapping("/{id}/resume/provider")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponse<BookingResponse>> resumeByProvider(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        BookingResponse response = bookingService.resumeBooking(user.getId(), id, false);
        return ResponseEntity.ok(ApiResponse.success("Booking resumed", response));
    }

    // Customer cancels booking
    @PutMapping("/{id}/cancel/customer")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<BookingResponse>> cancelByCustomer(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestBody CancelRequest request) {
        BookingResponse response = bookingService.cancelByCustomer(user.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Booking cancelled", response));
    }

    // Provider cancels booking
    @PutMapping("/{id}/cancel/provider")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponse<BookingResponse>> cancelByProvider(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestBody CancelRequest request) {
        BookingResponse response = bookingService.cancelByProvider(user.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Booking cancelled", response));
    }

    // Customer views their bookings
    @GetMapping("/my/customer")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getCustomerBookings(
            @AuthenticationPrincipal User user) {
        List<BookingResponse> response = bookingService.getCustomerBookings(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Bookings fetched", response));
    }

    // Provider views their bookings
    @GetMapping("/my/provider")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getProviderBookings(
            @AuthenticationPrincipal User user) {
        List<BookingResponse> response = bookingService.getProviderBookings(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Bookings fetched", response));
    }
}