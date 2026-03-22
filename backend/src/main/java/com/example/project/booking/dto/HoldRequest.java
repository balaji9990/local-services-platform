package com.example.project.booking.dto;

import lombok.Data;

@Data
public class HoldRequest {
    private String reason;
    private double hoursWorked;
}