package com.village.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VillageInfoRequest(
        @NotBlank(message = "Village name is required") String villageName,
        @NotBlank(message = "District is required") String district,
        @NotBlank(message = "State is required") String state,
        @NotNull @Min(0) Integer population,
        @NotNull @Min(0) Integer schools,
        @NotNull @Min(0) Integer hospitals,
        String waterFacilities,
        String otherFacilities
) {}
