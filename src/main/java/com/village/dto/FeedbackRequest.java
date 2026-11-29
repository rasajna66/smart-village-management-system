package com.village.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record FeedbackRequest(
        @NotNull(message = "Complaint ID is required") Long complaintId,
        @NotNull(message = "Rating is required") @Min(1) @Max(5) Integer rating,
        String comments
) {}
