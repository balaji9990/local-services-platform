package com.example.project.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class BookingResponse {
    private Long id;
    private String customerName;
    private String providerName;
    private String categoryName;
    private String title;
    private String description;
    private String address;
    private String city;
    private LocalDateTime scheduledTime;
    private String status;
    private String cancellationReason;
    private String cancelledBy;
    private double totalAmount;
    private LocalDateTime createdAt;
}