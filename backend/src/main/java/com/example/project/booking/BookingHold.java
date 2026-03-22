package com.example.project.booking;

import com.example.project.common.enums.CancelledBy;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "booking_holds")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingHold {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(nullable = false)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CancelledBy heldBy;

    @Column(nullable = false)
    private double hoursWorked;

    @Column(nullable = false)
    private double dailyAmount;

    @Column(nullable = false)
    private double partialPaymentAmount;

    @Column(nullable = false)
    private boolean partialPaymentPaid = false;

    @Column(nullable = false)
    private double remainingAmount;

    @Column(nullable = false)
    private boolean remainingPaid = false;

    @Column(nullable = false)
    private LocalDateTime heldAt;

    @Column
    private LocalDateTime resumedAt;

    @PrePersist
    protected void onCreate() {
        this.heldAt = LocalDateTime.now();
    }
}