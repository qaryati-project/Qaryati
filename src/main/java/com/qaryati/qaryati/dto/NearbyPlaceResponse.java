package com.qaryati.qaryati.dto;

public record NearbyPlaceResponse(
        Long id,
        String placeName,
        String placeType,
        String direction
) {
}