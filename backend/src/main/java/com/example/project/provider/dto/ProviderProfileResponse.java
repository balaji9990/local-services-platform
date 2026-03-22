package com.example.project.provider.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProviderProfileResponse {
    private Long id;
    private String providerName;
    private String email;
    private String phone;
    private Long categoryId;
    private String categoryName;
    private int experienceYears;
    private double hourlyRate;
    private String description;
    private String city;
    private String area;
    private String pincode;
    private String verificationStatus;
    private double averageRating;
    private int totalJobsDone;
}