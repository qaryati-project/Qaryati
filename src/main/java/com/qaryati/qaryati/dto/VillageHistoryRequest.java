package com.qaryati.qaryati.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VillageHistoryRequest(

        @NotBlank(message = "Overview is required")
        @Size(max = 20000, message = "Overview must be at most 20000 characters")
        String overview,

        // Optional: the main reference of the overview, when documented.
        Long sourceId

) {
}