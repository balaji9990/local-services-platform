package com.example.project.booking;

import com.example.project.common.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Customer sees their bookings
    List<Booking> findByCustomerId(Long customerId);

    // Provider sees their bookings
    List<Booking> findByProviderId(Long providerId);

    // Filter by status
    List<Booking> findByCustomerIdAndStatus(Long customerId, BookingStatus status);
    List<Booking> findByProviderIdAndStatus(Long providerId, BookingStatus status);

    // Check double booking
    boolean existsByCustomerIdAndProviderIdAndStatus(
            Long customerId,
            Long providerId,
            BookingStatus status
    );

    // Admin - filter all bookings by status
    List<Booking> findByStatus(BookingStatus status);

    // Admin - count bookings by status
    long countByStatus(BookingStatus status);
}