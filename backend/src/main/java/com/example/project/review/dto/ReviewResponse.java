package com.example.project.review.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ReviewResponse {
    private Long id;
    private String reviewerName;
    private String revieweeName;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;
}