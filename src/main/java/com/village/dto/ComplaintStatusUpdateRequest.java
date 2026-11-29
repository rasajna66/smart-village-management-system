package com.village.dto;

import com.village.entity.ComplaintStatus;
import jakarta.validation.constraints.NotNull;

public record ComplaintStatusUpdateRequest(
        @NotNull(message = "Status is required") ComplaintStatus status,
        String remarks
) {}
