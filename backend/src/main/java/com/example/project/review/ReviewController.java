package com.example.project.review;

import com.example.project.common.response.ApiResponse;
import com.example.project.review.dto.ReviewRequest;
import com.example.project.review.dto.ReviewResponse;
import com.example.project.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    // Customer or provider creates review
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('PROVIDER')")
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            @AuthenticationPrincipal User user,
            @RequestBody ReviewRequest request) {
        ReviewResponse response = reviewService.createReview(user.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Review submitted successfully", response));
    }

    // Get all reviews for a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getReviewsForUser(
            @PathVariable Long userId) {
        List<ReviewResponse> response = reviewService.getReviewsForUser(userId);
        return ResponseEntity.ok(ApiResponse.success("Reviews fetched", response));
    }

    // Get review for specific booking
    @GetMapping("/booking/{bookingId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('PROVIDER')")
    public ResponseEntity<ApiResponse<ReviewResponse>> getReviewForBooking(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal User user) {
        ReviewResponse response = reviewService.getReviewForBooking(bookingId, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Review fetched", response));
    }
}
