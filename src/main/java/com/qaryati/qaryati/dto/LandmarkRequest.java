package com.qaryati.qaryati.dto;

import com.qaryati.qaryati.enums.LandmarkType;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LandmarkRequest(

        @NotBlank(message = "Arabic name is required")
        @Size(max = 200, message = "Arabic name must be at most 200 characters")
        String nameAr,

        @Size(max = 200, message = "English name must be at most 200 characters")
        String nameEn,

        @NotNull(message = "Landmark type is required")
        LandmarkType landmarkType,

        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,

        @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
        @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
        Double latitude,

        @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
        @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
        Double longitude,

        // Optional: the provenance of the landmark, when documented.
        Long sourceId

) {
}