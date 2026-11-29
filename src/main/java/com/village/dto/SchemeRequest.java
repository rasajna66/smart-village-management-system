package com.village.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SchemeRequest(
        @NotBlank(message = "Scheme name is required") @Size(max = 150) String schemeName,
        @NotBlank(message = "Description is required") String description,
        @NotBlank(message = "Eligibility is required") String eligibility,
        @NotBlank(message = "Required documents are required") String requiredDocuments,
        @Size(max = 255) String applicationLink
) {}
