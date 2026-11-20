package com.qaryati.qaryati.geocoding;

import org.springframework.web.client.RestClientException;
import java.time.Duration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Collections;

@Component
public class NominatimGeocodingClient implements GeocodingClient {

    private final RestClient restClient;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final int MAX_CACHE_SIZE = 500;
    private static final long MIN_REQUEST_INTERVAL_MS = 1000;
    private long lastRequestTime = 0;

private final Map<String, GeoCoordinates> cache =
        Collections.synchronizedMap(
                new LinkedHashMap<String, GeoCoordinates>() {
                    @Override
                    protected boolean removeEldestEntry(
                            Map.Entry<String, GeoCoordinates> eldest) {
                        return size() > MAX_CACHE_SIZE;
                    }
                }
        );

    public NominatimGeocodingClient(
            @Value("${geocoding.nominatim.base-url}") String baseUrl) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();

        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .defaultHeader("User-Agent", "Qaryati/1.0 (educational project)")
                .build();
    }

    @Override
    public synchronized Optional<GeoCoordinates> findCoordinates(String placeName) {
        if (placeName == null || placeName.isBlank()) {
    return Optional.empty();
}

String cacheKey = placeName.trim().toLowerCase(java.util.Locale.ROOT);

GeoCoordinates cachedCoordinates = cache.get(cacheKey);

if (cachedCoordinates != null) {
    return Optional.of(cachedCoordinates);
}

try {
    waitForRateLimit();

    String response;

    try {
        response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search")
                            .queryParam("q", placeName)
                            .queryParam("format", "json")
                            .queryParam("limit", 1)
                            .build())
                                .retrieve()
            .body(String.class);
    } finally {
        lastRequestTime = System.currentTimeMillis();
    }
            if (response == null || response.isBlank()) {
                return Optional.empty();
            }

            var results = objectMapper.readTree(response);

            if (!results.isArray() || results.isEmpty()) {
                return Optional.empty();
            }

            var firstResult = results.get(0);

            double latitude = Double.parseDouble(
                    firstResult.get("lat").stringValue());

            double longitude = Double.parseDouble(
                    firstResult.get("lon").stringValue());

            GeoCoordinates coordinates = new GeoCoordinates(latitude, longitude);

cache.put(cacheKey, coordinates);

return Optional.of(coordinates);

        } catch (RuntimeException e) {
            return Optional.empty();
        }

    }

    private synchronized void waitForRateLimit() {
    long currentTime = System.currentTimeMillis();
    long elapsedTime = currentTime - lastRequestTime;

    if (elapsedTime < MIN_REQUEST_INTERVAL_MS) {
        long waitTime = MIN_REQUEST_INTERVAL_MS - elapsedTime;

        try {
            Thread.sleep(waitTime);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Interrupted while waiting for geocoding rate limit", e);
        }
    }

    
}

}
