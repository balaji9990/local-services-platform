package com.example.project.payment;

import com.example.project.booking.Booking;
import com.example.project.booking.BookingHold;
import com.example.project.booking.BookingHoldRepository;
import com.example.project.booking.BookingRepository;
import com.example.project.common.enums.BookingStatus;
import com.example.project.common.enums.PaymentStatus;
import com.example.project.common.enums.PaymentType;
import com.example.project.common.exception.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final BookingHoldRepository bookingHoldRepository;

    private static final double PLATFORM_COMMISSION_PERCENT = 10.0;

    // Called when booking goes ON_HOLD
    // Customer pays 50% immediately
    public Payment createHoldPartialPayment(Booking booking, BookingHold hold) {

        double dailyAmount = hold.getDailyAmount();
        double partialAmount = dailyAmount * 0.50;
        double commission = partialAmount * PLATFORM_COMMISSION_PERCENT / 100;
        double providerAmount = partialAmount - commission;

        Payment payment = Payment.builder()
                .booking(booking)
                .customer(booking.getCustomer())
                .hold(hold)
                .amount(partialAmount)
                .platformCommission(commission)
                .providerAmount(providerAmount)
                .paymentType(PaymentType.PARTIAL_HOLD)
                .paymentStatus(PaymentStatus.PENDING)
                .build();

        return paymentRepository.save(payment);
    }

    // Customer pays partial hold amount
    public Payment payHoldPartial(Long customerId, Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new AppException("Payment not found", HttpStatus.NOT_FOUND));

        // Verify customer owns this payment
        if (!payment.getCustomer().getId().equals(customerId)) {
            throw new AppException("Unauthorized", HttpStatus.FORBIDDEN);
        }

        // Verify payment is pending
        if (payment.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new AppException("Payment already processed", HttpStatus.BAD_REQUEST);
        }

        // Simulate payment success
        payment.setPaymentStatus(PaymentStatus.HELD);
        payment.setPaidAt(LocalDateTime.now());
        paymentRepository.save(payment);

        // Update hold partial payment status
        BookingHold hold = payment.getHold();
        hold.setPartialPaymentPaid(true);
        bookingHoldRepository.save(hold);

        return payment;
    }

    // Called when booking resumes
    // Release previous hold remaining 50% to provider
    public void releaseRemainingHoldPayment(Long bookingId) {

        // Find all unpaid remaining hold payments
        List<Payment> payments = paymentRepository
                .findByBookingIdAndPaymentStatus(bookingId, PaymentStatus.HELD);

        for (Payment payment : payments) {
            if (payment.getPaymentType() == PaymentType.PARTIAL_HOLD
                    && payment.getHold() != null
                    && !payment.getHold().isRemainingPaid()) {

                // Create remaining payment record
                double remainingAmount = payment.getHold().getRemainingAmount();
                double commission = remainingAmount * PLATFORM_COMMISSION_PERCENT / 100;
                double providerAmount = remainingAmount - commission;

                Payment remainingPayment = Payment.builder()
                        .booking(payment.getBooking())
                        .customer(payment.getCustomer())
                        .hold(payment.getHold())
                        .amount(remainingAmount)
                        .platformCommission(commission)
                        .providerAmount(providerAmount)
                        .paymentType(PaymentType.REMAINING_HOLD)
                        .paymentStatus(PaymentStatus.PENDING)
                        .build();

                paymentRepository.save(remainingPayment);

                // Mark hold remaining as paid
                payment.getHold().setRemainingPaid(true);
                bookingHoldRepository.save(payment.getHold());
            }
        }
    }

    // Customer pays final amount when booking completes
    public Payment createFinalPayment(Long customerId, Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new AppException("Booking not found", HttpStatus.NOT_FOUND));

        // Verify booking is completed
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new AppException("Booking is not completed yet", HttpStatus.BAD_REQUEST);
        }

        // Check final payment not already made
        paymentRepository.findByBookingIdAndPaymentType(bookingId, PaymentType.FINAL_PAYMENT)
                .ifPresent(p -> {
                    throw new AppException("Final payment already made", HttpStatus.BAD_REQUEST);
                });

        // Calculate remaining balance
        double totalPaid = paymentRepository.findByBookingId(bookingId)
                .stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.HELD
                        || p.getPaymentStatus() == PaymentStatus.RELEASED)
                .mapToDouble(Payment::getAmount)
                .sum();

        double finalAmount = booking.getTotalAmount() - totalPaid;

        if (finalAmount <= 0) {
            throw new AppException("No remaining balance to pay", HttpStatus.BAD_REQUEST);
        }

        double commission = finalAmount * PLATFORM_COMMISSION_PERCENT / 100;
        double providerAmount = finalAmount - commission;

        Payment payment = Payment.builder()
                .booking(booking)
                .customer(booking.getCustomer())
                .amount(finalAmount)
                .platformCommission(commission)
                .providerAmount(providerAmount)
                .paymentType(PaymentType.FINAL_PAYMENT)
                .paymentStatus(PaymentStatus.PENDING)
                .build();

        return paymentRepository.save(payment);
    }

    // Customer pays final payment
    public Payment payFinal(Long customerId, Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new AppException("Payment not found", HttpStatus.NOT_FOUND));

        if (!payment.getCustomer().getId().equals(customerId)) {
            throw new AppException("Unauthorized", HttpStatus.FORBIDDEN);
        }

        if (payment.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new AppException("Payment already processed", HttpStatus.BAD_REQUEST);
        }

        // Simulate payment success
        payment.setPaymentStatus(PaymentStatus.HELD);
        payment.setPaidAt(LocalDateTime.now());
        paymentRepository.save(payment);

        // Release all held payments to provider
        releaseAllToProvider(payment.getBooking().getId());

        return payment;
    }

    // Release all held payments to provider after final payment
    private void releaseAllToProvider(Long bookingId) {
        List<Payment> payments = paymentRepository.findByBookingId(bookingId);

        for (Payment payment : payments) {
            if (payment.getPaymentStatus() == PaymentStatus.HELD) {
                payment.setPaymentStatus(PaymentStatus.RELEASED);
                payment.setReleasedAt(LocalDateTime.now());
                paymentRepository.save(payment);
            }
        }
    }

    // Cancellation fee - customer pays ₹100 penalty
    public Payment createCancellationFee(Long customerId, Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new AppException("Booking not found", HttpStatus.NOT_FOUND));

        double cancellationFee = 100.0;
        double commission = cancellationFee * PLATFORM_COMMISSION_PERCENT / 100;
        double providerAmount = cancellationFee - commission;

        Payment payment = Payment.builder()
                .booking(booking)
                .customer(booking.getCustomer())
                .amount(cancellationFee)
                .platformCommission(commission)
                .providerAmount(providerAmount)
                .paymentType(PaymentType.CANCELLATION_FEE)
                .paymentStatus(PaymentStatus.PENDING)
                .build();

        return paymentRepository.save(payment);
    }

    // Get all payments for a booking
    public List<Payment> getBookingPayments(Long bookingId) {
        return paymentRepository.findByBookingId(bookingId);
    }

    // Get all payments for a customer
    public List<Payment> getCustomerPayments(Long customerId) {
        return paymentRepository.findByCustomerId(customerId);
    }
}
