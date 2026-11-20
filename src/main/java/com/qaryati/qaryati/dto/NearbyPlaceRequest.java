package com.qaryati.qaryati.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NearbyPlaceRequest(

        @NotBlank
        @Size(max = 200)
        String placeName,

        @NotBlank
        @Size(max = 30)
        String placeType,

        @Size(max = 100)
        String direction

) {
}