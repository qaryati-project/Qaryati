package com.qaryati.qaryati.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record HistoricalEventRequest(

        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must be at most 200 characters")
        String title,

        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,

        @NotNull(message = "Start year is required")
        @Min(value = -5000, message = "Start year must be -5000 or later")
        @Max(value = 2100, message = "Start year must be 2100 or earlier")
        Integer startYear,

        @Min(value = -5000, message = "End year must be -5000 or later")
        @Max(value = 2100, message = "End year must be 2100 or earlier")
        Integer endYear,

        // Optional: the provenance of the event, when documented.
        Long sourceId

) {
}