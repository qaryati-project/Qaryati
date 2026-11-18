package com.qaryati.qaryati.geocoding;

import java.math.BigDecimal;

import com.qaryati.qaryati.entity.Village;

import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class VillageGeocodingService {

    private final GeocodingClient geocodingClient;

    public VillageGeocodingService(GeocodingClient geocodingClient) {
        this.geocodingClient = geocodingClient;
    }
    public Optional<GeoCoordinates> findVillageCoordinates(String villageName) {
    return geocodingClient.findCoordinates(villageName);
}
public BigDecimal toBigDecimal(double coordinate) {
    return BigDecimal.valueOf(coordinate)
            .setScale(6, java.math.RoundingMode.HALF_UP);
}

public boolean fillCoordinates(Village village) {
    if (village == null || village.getNameAr() == null
            || village.getNameAr().isBlank()) {
        return false;
    }

    Optional<GeoCoordinates> result =
            findVillageCoordinates(village.getNameAr());

    if (result.isEmpty()) {
        return false;
    }

    GeoCoordinates coordinates = result.get();

    village.setLatitude(toBigDecimal(coordinates.latitude()));
    village.setLongitude(toBigDecimal(coordinates.longitude()));

    return true;
}
}