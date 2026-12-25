package com.certed.trainerbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeAccessResponse {

    private Long userId;

    private boolean hasActiveSubscription;

    private String planName;

    private Long productId;

    private Integer totalResumeViews;

    private Integer usedResumeViews;

    private Integer remainingResumeViews;

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private boolean expired;
}