package com.qaryati.qaryati.dto;

public record LatestPopulationResponse(
        Long villageId,
        String villageName,
        int population,
        int referenceYear,
        String status
) {
}
