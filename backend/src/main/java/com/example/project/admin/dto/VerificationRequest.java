package com.example.project.admin.dto;

import lombok.Data;

@Data
public class VerificationRequest {
    private String status;       // "APPROVED" or "REJECTED"
    private String rejectionReason; // only needed when rejecting
}