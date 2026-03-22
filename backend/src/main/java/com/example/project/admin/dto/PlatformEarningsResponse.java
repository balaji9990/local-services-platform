package com.example.project.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PlatformEarningsResponse {
    private double totalEarnings;
    private double pendingEarnings;
    private long totalBookings;
    private long completedBookings;
    private long cancelledBookings;
}