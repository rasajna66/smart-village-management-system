package com.village.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "Name is required") @Size(max = 100) String name,
        @NotBlank(message = "Phone is required") @Size(min = 10, max = 15) String phone,
        @NotBlank(message = "Address is required") @Size(max = 255) String address,
        String newPassword
) {}
