package com.example.project.admin;

import com.example.project.admin.dto.PlatformEarningsResponse;
import com.example.project.admin.dto.VerificationRequest;
import com.example.project.booking.Booking;
import com.example.project.booking.BookingRepository;
import com.example.project.booking.dto.BookingResponse;
import com.example.project.category.ServiceCategory;
import com.example.project.category.ServiceCategoryRepository;
import com.example.project.common.enums.BookingStatus;
import com.example.project.common.enums.PaymentStatus;
import com.example.project.common.enums.Role;
import com.example.project.common.enums.VerificationStatus;
import com.example.project.common.exception.AppException;
import com.example.project.notification.NotificationService;
import com.example.project.payment.Payment;
import com.example.project.payment.PaymentRepository;
import com.example.project.provider.ProviderProfile;
import com.example.project.provider.ProviderProfileRepository;
import com.example.project.provider.dto.ProviderProfileResponse;
import com.example.project.user.User;
import com.example.project.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final ProviderProfileRepository providerProfileRepository;
    private final NotificationService notificationService;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final ServiceCategoryRepository serviceCategoryRepository;

    // Get all pending providers
    public List<ProviderProfileResponse> getPendingProviders() {
        return providerProfileRepository
                .findByVerificationStatus(VerificationStatus.PENDING)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get all providers
    public List<ProviderProfileResponse> getAllProviders() {
        return providerProfileRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get single provider
    public ProviderProfileResponse getProviderById(Long profileId) {
        ProviderProfile profile = providerProfileRepository.findById(profileId)
                .orElseThrow(() -> new AppException("Provider not found", HttpStatus.NOT_FOUND));
        return mapToResponse(profile);
    }

    // Approve or reject provider
    public ProviderProfileResponse verifyProvider(Long profileId, VerificationRequest request) {

        ProviderProfile profile = providerProfileRepository.findById(profileId)
                .orElseThrow(() -> new AppException("Provider not found", HttpStatus.NOT_FOUND));

        VerificationStatus status;
        try {
            status = VerificationStatus.valueOf(request.getStatus().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new AppException("Invalid status. Use APPROVED or REJECTED",
                    HttpStatus.BAD_REQUEST);
        }

        if (status == VerificationStatus.REJECTED &&
                (request.getRejectionReason() == null ||
                        request.getRejectionReason().isBlank())) {
            throw new AppException("Rejection reason is required", HttpStatus.BAD_REQUEST);
        }

        profile.setVerificationStatus(status);
        profile.setRejectionReason(
                status == VerificationStatus.APPROVED ? null : request.getRejectionReason()
        );

        providerProfileRepository.save(profile);

        if (status == VerificationStatus.APPROVED) {
            notificationService.sendProviderVerifiedEmail(
                    profile.getUser().getEmail(),
                    profile.getUser().getName()
            );
        } else {
            notificationService.sendProviderRejectedEmail(
                    profile.getUser().getEmail(),
                    profile.getUser().getName(),
                    request.getRejectionReason()
            );
        }

        return mapToResponse(profile);
    }

    // View all bookings
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(this::mapToBookingResponse)
                .toList();
    }

    // View bookings by status
    public List<BookingResponse> getBookingsByStatus(BookingStatus status) {
        return bookingRepository.findByStatus(status)
                .stream()
                .map(this::mapToBookingResponse)
                .toList();
    }

    // View all payments
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    // Platform earnings report
    public PlatformEarningsResponse getPlatformEarnings() {
        List<Payment> allPayments = paymentRepository.findAll();

        double totalEarnings = allPayments.stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.RELEASED)
                .mapToDouble(Payment::getPlatformCommission)
                .sum();

        double pendingEarnings = allPayments.stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.HELD)
                .mapToDouble(Payment::getPlatformCommission)
                .sum();

        long totalBookings = bookingRepository.count();
        long completedBookings = bookingRepository.countByStatus(BookingStatus.COMPLETED);
        long cancelledBookings = bookingRepository.countByStatus(BookingStatus.CANCELLED);

        return new PlatformEarningsResponse(
                totalEarnings,
                pendingEarnings,
                totalBookings,
                completedBookings,
                cancelledBookings
        );
    }

    // Suspend user
    public void suspendUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

        if (user.getRole() == Role.ADMIN) {
            throw new AppException("Cannot suspend admin", HttpStatus.FORBIDDEN);
        }

        user.setActive(false);
        userRepository.save(user);
    }

    // Activate user
    public void activateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));
        user.setActive(true);
        userRepository.save(user);
    }

    // Add service category
    public ServiceCategory addCategory(String name, String description) {
        if (serviceCategoryRepository.existsByName(name)) {
            throw new AppException("Category already exists", HttpStatus.BAD_REQUEST);
        }

        ServiceCategory category = ServiceCategory.builder()
                .name(name)
                .description(description)
                .isActive(true)
                .build();

        return serviceCategoryRepository.save(category);
    }

    // Deactivate category
    public void deactivateCategory(Long categoryId) {
        ServiceCategory category = serviceCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new AppException("Category not found", HttpStatus.NOT_FOUND));
        category.setActive(false);
        serviceCategoryRepository.save(category);
    }

    // Map provider to response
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

    // Map booking to response
    private BookingResponse mapToBookingResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getCustomer().getName(),
                booking.getProvider().getUser().getName(),
                booking.getCategory().getName(),
                booking.getTitle(),
                booking.getDescription(),
                booking.getAddress(),
                booking.getCity(),
                booking.getScheduledTime(),
                booking.getStatus().name(),
                booking.getCancellationReason(),
                booking.getCancelledBy() != null ? booking.getCancelledBy().name() : null,
                booking.getTotalAmount(),
                booking.getCreatedAt()
        );
    }
}