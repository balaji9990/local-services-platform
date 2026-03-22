package com.example.project.booking;

import com.example.project.category.ServiceCategory;
import com.example.project.common.enums.BookingStatus;
import com.example.project.common.enums.CancelledBy;
import com.example.project.provider.ProviderProfile;
import com.example.project.user.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @ManyToOne
    @JoinColumn(name = "provider_id", nullable = false)
    private ProviderProfile provider;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private ServiceCategory category;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private LocalDateTime scheduledTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status;

    @Column
    private String cancellationReason;

    @Enumerated(EnumType.STRING)
    @Column
    private CancelledBy cancelledBy;

    @Column(nullable = false)
    private double totalAmount;

    @Column(nullable = false)
    private boolean directRequest = false;

    @Column
    private Long requestedByCustomerId;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.status = BookingStatus.PENDING;
    }
}