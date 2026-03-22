package com.example.project.review;

import com.example.project.booking.Booking;
import com.example.project.booking.BookingRepository;
import com.example.project.common.enums.BookingStatus;
import com.example.project.common.exception.AppException;
import com.example.project.notification.NotificationService;
import com.example.project.provider.ProviderProfile;
import com.example.project.provider.ProviderProfileRepository;
import com.example.project.review.dto.ReviewRequest;
import com.example.project.review.dto.ReviewResponse;
import com.example.project.user.User;
import com.example.project.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final ProviderProfileRepository providerProfileRepository;
    private final NotificationService notificationService;

    // Customer or provider creates review
    @Transactional
    public ReviewResponse createReview(Long reviewerId, ReviewRequest request) {

        // 1. Validate rating
        if (request.getRating() < 1 || request.getRating() > 5) {
            throw new AppException("Rating must be between 1 and 5", HttpStatus.BAD_REQUEST);
        }

        // 2. Get booking
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new AppException("Booking not found", HttpStatus.NOT_FOUND));

        // 3. Only completed bookings can be reviewed
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new AppException("Only completed bookings can be reviewed",
                    HttpStatus.BAD_REQUEST);
        }

        // 4. Get reviewer
        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

        // 5. Check reviewer is part of this booking
        boolean isCustomer = booking.getCustomer().getId().equals(reviewerId);
        boolean isProvider = booking.getProvider().getUser().getId().equals(reviewerId);

        if (!isCustomer && !isProvider) {
            throw new AppException("You are not part of this booking", HttpStatus.FORBIDDEN);
        }

        // 6. Check already reviewed
        if (reviewRepository.existsByBookingIdAndReviewerId(
                request.getBookingId(), reviewerId)) {
            throw new AppException("You have already reviewed this booking",
                    HttpStatus.BAD_REQUEST);
        }

        // 7. Determine reviewee
        User reviewee = isCustomer
                ? booking.getProvider().getUser()
                : booking.getCustomer();

        // 8. Save review
        Review review = Review.builder()
                .booking(booking)
                .reviewer(reviewer)
                .reviewee(reviewee)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        reviewRepository.save(review);

        // 9. Update provider average rating
        // Only customer reviews count toward provider rating
        if (isCustomer) {
            updateProviderRating(booking.getProvider());
        }

        // 10. Notify reviewee
        notificationService.sendReviewReceivedEmail(
                reviewee.getEmail(),
                reviewee.getName(),
                reviewer.getName(),
                request.getRating()
        );

        return mapToResponse(review);
    }

    // Get all reviews for a user
    public List<ReviewResponse> getReviewsForUser(Long userId) {
        return reviewRepository.findByRevieweeId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get review for specific booking
    public ReviewResponse getReviewForBooking(Long bookingId, Long reviewerId) {
        Review review = reviewRepository
                .findByBookingIdAndReviewerId(bookingId, reviewerId)
                .orElseThrow(() -> new AppException("Review not found", HttpStatus.NOT_FOUND));
        return mapToResponse(review);
    }

    // Update provider average rating
    private void updateProviderRating(ProviderProfile provider) {
        Double avgRating = reviewRepository
                .findAverageRatingByRevieweeId(provider.getUser().getId());

        if (avgRating != null) {
            provider.setAverageRating(avgRating);
            providerProfileRepository.save(provider);
        }
    }

    // Map entity to response
    private ReviewResponse mapToResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getReviewer().getName(),
                review.getReviewee().getName(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}