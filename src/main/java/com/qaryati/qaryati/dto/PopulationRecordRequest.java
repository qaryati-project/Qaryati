package com.qaryati.qaryati.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PopulationRecordRequest(

        @NotNull(message = "Population is required")
        @Min(value = 0, message = "Population cannot be negative")
        @Max(value = 1000000, message = "Population must not exceed 1,000,000")
        Integer population,

        @NotNull(message = "Reference year is required")
        @Min(value = 1500, message = "Reference year must be 1500 or later")
        Integer referenceYear,

        @NotNull(message = "A source is required for every population record")
        Long sourceId,

        @Size(max = 1000, message = "Notes must be at most 1000 characters")
        String notes

) {
}
