package com.qaryati.qaryati.geocoding;

import java.util.Optional;

public interface GeocodingClient {

    Optional<GeoCoordinates> findCoordinates(String placeName);

}