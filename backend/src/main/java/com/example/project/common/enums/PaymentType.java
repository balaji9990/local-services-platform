package com.example.project.common.enums;

public enum PaymentType {
    PARTIAL_HOLD,       // 50% paid when work goes on hold
    REMAINING_HOLD,     // remaining 50% paid on next resume
    FINAL_PAYMENT,      // final payment when work completes
    CANCELLATION_FEE    // penalty if cancelled after confirmed
}