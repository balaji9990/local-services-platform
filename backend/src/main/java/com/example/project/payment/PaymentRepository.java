package com.example.project.payment;

import com.example.project.common.enums.PaymentStatus;
import com.example.project.common.enums.PaymentType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByBookingId(Long bookingId);

    List<Payment> findByCustomerId(Long customerId);

    Optional<Payment> findByBookingIdAndPaymentType(
            Long bookingId,
            PaymentType paymentType
    );

    List<Payment> findByPaymentStatus(PaymentStatus status);

    List<Payment> findByBookingIdAndPaymentStatus(
            Long bookingId,
            PaymentStatus status
    );
}
