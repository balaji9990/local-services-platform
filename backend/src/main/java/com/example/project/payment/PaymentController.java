package com.example.project.payment;

import com.example.project.common.response.ApiResponse;
import com.example.project.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    // Customer pays partial hold amount
    @PutMapping("/{paymentId}/pay-hold-partial")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<Payment>> payHoldPartial(
            @AuthenticationPrincipal User user,
            @PathVariable Long paymentId) {
        Payment payment = paymentService.payHoldPartial(user.getId(), paymentId);
        return ResponseEntity.ok(ApiResponse.success("Partial payment successful", payment));
    }

    // Customer creates final payment after work done
    @PostMapping("/final/{bookingId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<Payment>> createFinalPayment(
            @AuthenticationPrincipal User user,
            @PathVariable Long bookingId) {
        Payment payment = paymentService.createFinalPayment(user.getId(), bookingId);
        return ResponseEntity.ok(ApiResponse.success("Final payment created", payment));
    }

    // Customer pays final payment
    @PutMapping("/{paymentId}/pay-final")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<Payment>> payFinal(
            @AuthenticationPrincipal User user,
            @PathVariable Long paymentId) {
        Payment payment = paymentService.payFinal(user.getId(), paymentId);
        return ResponseEntity.ok(ApiResponse.success("Final payment successful", payment));
    }

    // Get all payments for a booking
    @GetMapping("/booking/{bookingId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('PROVIDER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<Payment>>> getBookingPayments(
            @PathVariable Long bookingId) {
        List<Payment> payments = paymentService.getBookingPayments(bookingId);
        return ResponseEntity.ok(ApiResponse.success("Payments fetched", payments));
    }

    // Customer views their payments
    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<List<Payment>>> getMyPayments(
            @AuthenticationPrincipal User user) {
        List<Payment> payments = paymentService.getCustomerPayments(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Payments fetched", payments));
    }
}
