package com.qaryati.qaryati.dto;

import com.qaryati.qaryati.enums.CulturalCharacteristicType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CulturalCharacteristicRequest(

    @NotBlank(message = "Arabic name is required")
    @Size(max = 200)
    String nameAr,

    @Size(max = 200)
    String nameEn,

    @NotNull(message = "Characteristic type is required")
    CulturalCharacteristicType characteristicType,

    @Size(max = 2000)
    String description,

    @Positive(message = "Source ID must be positive")
    Long sourceId

) {
}