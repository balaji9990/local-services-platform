package com.example.project.booking;

import com.example.project.booking.dto.*;
import com.example.project.category.ServiceCategory;
import com.example.project.category.ServiceCategoryRepository;
import com.example.project.common.enums.BookingStatus;
import com.example.project.common.enums.CancelledBy;
import com.example.project.common.enums.VerificationStatus;
import com.example.project.common.exception.AppException;
import com.example.project.notification.NotificationService;
import com.example.project.payment.PaymentService;
import com.example.project.provider.ProviderProfile;
import com.example.project.provider.ProviderProfileRepository;
import com.example.project.user.User;
import com.example.project.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ProviderProfileRepository providerProfileRepository;
    private final ServiceCategoryRepository serviceCategoryRepository;
    private final UserRepository userRepository;
    private final BookingHoldRepository bookingHoldRepository;
    private final NotificationService notificationService;
    @Lazy
    private final PaymentService paymentService;

    // Customer creates booking
    @Transactional
    public BookingResponse createBooking(Long customerId, BookingRequest request) {

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new AppException("Customer not found", HttpStatus.NOT_FOUND));

        ProviderProfile provider = providerProfileRepository.findById(request.getProviderId())
                .orElseThrow(() -> new AppException("Provider not found", HttpStatus.NOT_FOUND));

        if (provider.getVerificationStatus() != VerificationStatus.APPROVED) {
            throw new AppException("Provider is not verified", HttpStatus.BAD_REQUEST);
        }

        ServiceCategory category = serviceCategoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new AppException("Category not found", HttpStatus.NOT_FOUND));

        boolean alreadyBooked = bookingRepository.existsByCustomerIdAndProviderIdAndStatus(
                customerId,
                request.getProviderId(),
                BookingStatus.PENDING
        );
        if (alreadyBooked) {
            throw new AppException("You already have a pending booking with this provider",
                    HttpStatus.BAD_REQUEST);
        }

        Booking booking = Booking.builder()
                .customer(customer)
                .provider(provider)
                .category(category)
                .title(request.getTitle())
                .description(request.getDescription())
                .address(request.getAddress())
                .city(request.getCity())
                .scheduledTime(request.getScheduledTime())
                .totalAmount(provider.getHourlyRate())
                .directRequest(false)
                .build();

        bookingRepository.save(booking);

        // Notify provider of new booking
        notificationService.sendBookingCreatedToProvider(
                booking.getProvider().getUser().getEmail(),
                booking.getProvider().getUser().getName(),
                booking.getCustomer().getName(),
                booking.getTitle()
        );

        return mapToResponse(booking);
    }

    // Customer directly requests specific provider
    @Transactional
    public BookingResponse directRequest(Long customerId, DirectRequestDTO request) {

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new AppException("Customer not found", HttpStatus.NOT_FOUND));

        ProviderProfile provider = providerProfileRepository.findById(request.getProviderId())
                .orElseThrow(() -> new AppException("Provider not found", HttpStatus.NOT_FOUND));

        if (provider.getVerificationStatus() != VerificationStatus.APPROVED) {
            throw new AppException("Provider is not verified", HttpStatus.BAD_REQUEST);
        }

        ServiceCategory category = serviceCategoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new AppException("Category not found", HttpStatus.NOT_FOUND));

        Booking booking = Booking.builder()
                .customer(customer)
                .provider(provider)
                .category(category)
                .title(request.getTitle())
                .description(request.getDescription())
                .address(request.getAddress())
                .city(request.getCity())
                .scheduledTime(request.getScheduledTime())
                .totalAmount(provider.getHourlyRate())
                .directRequest(true)
                .requestedByCustomerId(customerId)
                .build();

        bookingRepository.save(booking);

        // Notify provider of direct request
        notificationService.sendBookingCreatedToProvider(
                booking.getProvider().getUser().getEmail(),
                booking.getProvider().getUser().getName(),
                booking.getCustomer().getName(),
                booking.getTitle()
        );

        return mapToResponse(booking);
    }

    // Provider accepts booking
    @Transactional
    public BookingResponse acceptBooking(Long userId, Long bookingId) {
        Booking booking = getBookingForProvider(userId, bookingId);

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new AppException("Booking is not in pending state", HttpStatus.BAD_REQUEST);
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);

        // Notify customer booking confirmed
        notificationService.sendBookingConfirmedToCustomer(
                booking.getCustomer().getEmail(),
                booking.getCustomer().getName(),
                booking.getProvider().getUser().getName(),
                booking.getTitle()
        );

        return mapToResponse(booking);
    }

    // Provider starts job
    @Transactional
    public BookingResponse startJob(Long userId, Long bookingId) {
        Booking booking = getBookingForProvider(userId, bookingId);

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new AppException("Booking is not confirmed yet", HttpStatus.BAD_REQUEST);
        }

        booking.setStatus(BookingStatus.IN_PROGRESS);
        bookingRepository.save(booking);
        return mapToResponse(booking);
    }

    // Customer marks work done
    @Transactional
    public BookingResponse completeBooking(Long customerId, Long bookingId) {
        Booking booking = getBookingForCustomer(customerId, bookingId);

        if (booking.getStatus() != BookingStatus.IN_PROGRESS) {
            throw new AppException("Booking is not in progress", HttpStatus.BAD_REQUEST);
        }

        // Calculate total from all hold records
        double totalFromHolds = bookingHoldRepository.findByBookingId(bookingId)
                .stream()
                .mapToDouble(BookingHold::getDailyAmount)
                .sum();

        // Update total amount
        booking.setTotalAmount(totalFromHolds);
        booking.setStatus(BookingStatus.COMPLETED);
        bookingRepository.save(booking);

        // Notify both parties
        notificationService.sendBookingCompletedEmail(
                booking.getCustomer().getEmail(),
                booking.getCustomer().getName(),
                booking.getTitle()
        );
        notificationService.sendBookingCompletedEmail(
                booking.getProvider().getUser().getEmail(),
                booking.getProvider().getUser().getName(),
                booking.getTitle()
        );

        return mapToResponse(booking);
    }

    // Put booking on hold
    @Transactional
    public BookingResponse holdBooking(Long userId, Long bookingId,
                                       HoldRequest request, boolean isCustomer) {

        Booking booking = isCustomer
                ? getBookingForCustomer(userId, bookingId)
                : getBookingForProvider(userId, bookingId);

        if (booking.getStatus() != BookingStatus.IN_PROGRESS) {
            throw new AppException("Only in progress bookings can be put on hold",
                    HttpStatus.BAD_REQUEST);
        }

        bookingHoldRepository.findByBookingIdAndResumedAtIsNull(bookingId)
                .ifPresent(h -> {
                    throw new AppException("Booking is already on hold",
                            HttpStatus.BAD_REQUEST);
                });

        double dailyAmount = request.getHoursWorked() * booking.getProvider().getHourlyRate();
        double partialAmount = dailyAmount * 0.50;
        double remainingAmount = dailyAmount * 0.50;

        BookingHold hold = BookingHold.builder()
                .booking(booking)
                .reason(request.getReason())
                .heldBy(isCustomer ? CancelledBy.CUSTOMER : CancelledBy.PROVIDER)
                .hoursWorked(request.getHoursWorked())
                .dailyAmount(dailyAmount)
                .partialPaymentAmount(partialAmount)
                .remainingAmount(remainingAmount)
                .build();

        bookingHoldRepository.save(hold);

        paymentService.createHoldPartialPayment(booking, hold);

        booking.setStatus(BookingStatus.ON_HOLD);
        bookingRepository.save(booking);

        return mapToResponse(booking);
    }

    // Resume booking from hold
    @Transactional
    public BookingResponse resumeBooking(Long userId, Long bookingId, boolean isCustomer) {

        Booking booking = isCustomer
                ? getBookingForCustomer(userId, bookingId)
                : getBookingForProvider(userId, bookingId);

        if (booking.getStatus() != BookingStatus.ON_HOLD) {
            throw new AppException("Booking is not on hold", HttpStatus.BAD_REQUEST);
        }

        BookingHold hold = bookingHoldRepository
                .findByBookingIdAndResumedAtIsNull(bookingId)
                .orElseThrow(() -> new AppException("Hold record not found",
                        HttpStatus.NOT_FOUND));

        hold.setResumedAt(LocalDateTime.now());
        bookingHoldRepository.save(hold);

        paymentService.releaseRemainingHoldPayment(bookingId);

        booking.setStatus(BookingStatus.IN_PROGRESS);
        bookingRepository.save(booking);

        return mapToResponse(booking);
    }

    // Customer cancels booking
    @Transactional
    public BookingResponse cancelByCustomer(Long customerId, Long bookingId,
                                            CancelRequest request) {
        Booking booking = getBookingForCustomer(customerId, bookingId);

        if (booking.getStatus() == BookingStatus.COMPLETED ||
                booking.getStatus() == BookingStatus.CANCELLED) {
            throw new AppException("Booking cannot be cancelled", HttpStatus.BAD_REQUEST);
        }

        if (booking.getStatus() == BookingStatus.CONFIRMED ||
                booking.getStatus() == BookingStatus.IN_PROGRESS) {
            paymentService.createCancellationFee(customerId, bookingId);
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancellationReason(request.getReason());
        booking.setCancelledBy(CancelledBy.CUSTOMER);
        bookingRepository.save(booking);
        return mapToResponse(booking);
    }

    // Provider cancels booking
    @Transactional
    public BookingResponse cancelByProvider(Long providerId, Long bookingId,
                                            CancelRequest request) {
        Booking booking = getBookingForProvider(providerId, bookingId);

        if (booking.getStatus() == BookingStatus.COMPLETED ||
                booking.getStatus() == BookingStatus.CANCELLED) {
            throw new AppException("Booking cannot be cancelled", HttpStatus.BAD_REQUEST);
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancellationReason(request.getReason());
        booking.setCancelledBy(CancelledBy.PROVIDER);
        bookingRepository.save(booking);
        return mapToResponse(booking);
    }

    // Customer views their bookings
    public List<BookingResponse> getCustomerBookings(Long customerId) {
        return bookingRepository.findByCustomerId(customerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    public List<BookingResponse> getProviderBookings(Long userId) {
        // First get provider profile id from user id
        ProviderProfile provider = providerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException("Provider profile not found",
                        HttpStatus.NOT_FOUND));

        return bookingRepository.findByProviderId(provider.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Helper - get booking and verify customer owns it
    private Booking getBookingForCustomer(Long customerId, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new AppException("Booking not found", HttpStatus.NOT_FOUND));

        if (!booking.getCustomer().getId().equals(customerId)) {
            throw new AppException("Unauthorized", HttpStatus.FORBIDDEN);
        }
        return booking;
    }

    // Helper - get booking and verify provider owns it
    private Booking getBookingForProvider(Long userId, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new AppException("Booking not found", HttpStatus.NOT_FOUND));

        if (!booking.getProvider().getUser().getId().equals(userId)) {
            throw new AppException("Unauthorized", HttpStatus.FORBIDDEN);
        }
        return booking;
    }

    // Map entity to response
    private BookingResponse mapToResponse(Booking booking) {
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
