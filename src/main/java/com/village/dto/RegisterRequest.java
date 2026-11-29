package com.village.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Name is required") @Size(max = 100) String name,
        @NotBlank(message = "Email is required") @Email(message = "Valid email is required") @Size(max = 100) String email,
        @NotBlank(message = "Phone is required") @Size(min = 10, max = 15) String phone,
        @NotBlank(message = "Address is required") @Size(max = 255) String address,
        @NotBlank(message = "Password is required") @Size(min = 6, max = 100) String password
) {}
