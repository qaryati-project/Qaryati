package com.qaryati.qaryati.geocoding;

import org.springframework.web.client.RestClientException;
import java.time.Duration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Component
public class NominatimGeocodingClient implements GeocodingClient {

    private final RestClient restClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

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
    public Optional<GeoCoordinates> findCoordinates(String placeName) {
        if (placeName == null || placeName.isBlank()) {
            return Optional.empty();
        }

        try {
            String response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search")
                            .queryParam("q", placeName)
                            .queryParam("format", "json")
                            .queryParam("limit", 1)
                            .build())
                    .retrieve()
                    .body(String.class);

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

            return Optional.of(new GeoCoordinates(latitude, longitude));

        } catch (RestClientException e) {
            return Optional.empty();
        }

    }

}
