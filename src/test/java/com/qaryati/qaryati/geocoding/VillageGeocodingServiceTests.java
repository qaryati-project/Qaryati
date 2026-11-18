package com.qaryati.qaryati.geocoding;

import com.qaryati.qaryati.entity.Village;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VillageGeocodingServiceTests {

    @Test
    void fillsVillageCoordinatesWhenLocationIsFound() {
        GeocodingClient geocodingClient = mock(GeocodingClient.class);

        when(geocodingClient.findCoordinates("Nablus"))
                .thenReturn(Optional.of(
                        new GeoCoordinates(32.2211, 35.2544)
                ));

        VillageGeocodingService service =
                new VillageGeocodingService(geocodingClient);

        Village village = new Village();
        village.setNameAr("Nablus");

        boolean result = service.fillCoordinates(village);

        assertTrue(result);
        assertEquals(new BigDecimal("32.221100"), village.getLatitude());
        assertEquals(new BigDecimal("35.254400"), village.getLongitude());
    }
    @Test
void doesNotChangeCoordinatesWhenLocationIsNotFound() {
    GeocodingClient geocodingClient = mock(GeocodingClient.class);

    when(geocodingClient.findCoordinates("Unknown Village"))
            .thenReturn(Optional.empty());

    VillageGeocodingService service =
            new VillageGeocodingService(geocodingClient);

    Village village = new Village();
    village.setNameAr("Unknown Village");

    boolean result = service.fillCoordinates(village);

    assertFalse(result);
    assertNull(village.getLatitude());
    assertNull(village.getLongitude());
}
@Test
void doesNotSearchWhenVillageNameIsBlank() {
    GeocodingClient geocodingClient = mock(GeocodingClient.class);

    VillageGeocodingService service =
            new VillageGeocodingService(geocodingClient);

    Village village = new Village();
    village.setNameAr("   ");

    boolean result = service.fillCoordinates(village);

    assertFalse(result);
    assertNull(village.getLatitude());
    assertNull(village.getLongitude());

    verifyNoInteractions(geocodingClient);
}
}