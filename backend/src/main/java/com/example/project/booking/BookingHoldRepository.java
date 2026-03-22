package com.example.project.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BookingHoldRepository extends JpaRepository<BookingHold, Long> {

    List<BookingHold> findByBookingId(Long bookingId);

    Optional<BookingHold> findByBookingIdAndResumedAtIsNull(Long bookingId);
}