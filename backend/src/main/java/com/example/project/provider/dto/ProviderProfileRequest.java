package com.example.project.provider.dto;

import lombok.Data;

@Data
public class ProviderProfileRequest {
    private Long categoryId;
    private int experienceYears;
    private double hourlyRate;
    private String description;
    private String city;
    private String area;
    private String pincode;
    private String documentUrl;
}