package com.example.project.booking.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BookingRequest {
    private Long providerId;
    private Long categoryId;
    private String title;
    private String description;
    private String address;
    private String city;
    private LocalDateTime scheduledTime;
}