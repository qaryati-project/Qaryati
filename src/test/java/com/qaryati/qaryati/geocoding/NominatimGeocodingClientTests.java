package com.qaryati.qaryati.geocoding;

import static org.junit.jupiter.api.Assertions.assertEquals;


import java.lang.reflect.Field;
import java.util.Map;


import java.util.concurrent.atomic.AtomicInteger;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class NominatimGeocodingClientTests {

    @Test
    void returnsEmptyWhenPlaceNameIsNull() {
        NominatimGeocodingClient client =
                new NominatimGeocodingClient(
                        "https://nominatim.openstreetmap.org"
                );

        assertTrue(client.findCoordinates(null).isEmpty());
    }

    @Test
void returnsEmptyWhenPlaceNameIsBlank() {
    NominatimGeocodingClient client =
            new NominatimGeocodingClient(
                    "https://nominatim.openstreetmap.org"
            );

    assertTrue(client.findCoordinates("   ").isEmpty());
}

@Test
void returnsCoordinatesWhenApiRespondsSuccessfully() throws Exception {
    HttpServer server = HttpServer.create(
            new InetSocketAddress("127.0.0.1", 0), 0
    );

    server.createContext("/search", exchange -> {
        String json = """
                [{"lat":"32.2205316","lon":"35.2569374"}]
                """;

        byte[] body = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json"
        );
        exchange.sendResponseHeaders(200, body.length);

        try (var output = exchange.getResponseBody()) {
            output.write(body);
        }
    });

    server.start();

    try {
        String baseUrl = "http://127.0.0.1:"
                + server.getAddress().getPort();

        NominatimGeocodingClient client =
                new NominatimGeocodingClient(baseUrl);

        var result = client.findCoordinates("Nablus");

        assertTrue(result.isPresent());
        assertEquals(32.2205316, result.get().latitude(), 0.000001);
        assertEquals(35.2569374, result.get().longitude(), 0.000001);

    } finally {
        server.stop(0);
    }
}

@Test
void returnsEmptyWhenApiFindsNoLocation() throws Exception {
    HttpServer server = HttpServer.create(
            new InetSocketAddress("127.0.0.1", 0), 0
    );

    server.createContext("/search", exchange -> {
        byte[] body = "[]".getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json"
        );
        exchange.sendResponseHeaders(200, body.length);

        try (var output = exchange.getResponseBody()) {
            output.write(body);
        }
    });

    server.start();

    try {
        String baseUrl = "http://127.0.0.1:"
                + server.getAddress().getPort();

        NominatimGeocodingClient client =
                new NominatimGeocodingClient(baseUrl);

        assertTrue(
                client.findCoordinates("UnknownPlace123").isEmpty()
        );
    } finally {
        server.stop(0);
    }
}

@Test
void returnsEmptyWhenApiReturnsServerError() throws Exception {
    HttpServer server = HttpServer.create(
            new InetSocketAddress("127.0.0.1", 0), 0
    );

    server.createContext("/search", exchange -> {
        exchange.sendResponseHeaders(500, -1);
        exchange.close();
    });

    server.start();

    try {
        String baseUrl = "http://127.0.0.1:"
                + server.getAddress().getPort();

        NominatimGeocodingClient client =
                new NominatimGeocodingClient(baseUrl);

        assertTrue(client.findCoordinates("Nablus").isEmpty());
    } finally {
        server.stop(0);
    }
}

@Test
void cachesCoordinatesAndAvoidsDuplicateApiRequests() throws Exception {
    AtomicInteger requestCount = new AtomicInteger(0);

    HttpServer server = HttpServer.create(
            new InetSocketAddress("127.0.0.1", 0), 0
    );

    server.createContext("/search", exchange -> {
        requestCount.incrementAndGet();

        String json = """
                [{"lat":"32.2205316","lon":"35.2569374"}]
                """;

        byte[] body = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json"
        );
        exchange.sendResponseHeaders(200, body.length);

        try (var output = exchange.getResponseBody()) {
            output.write(body);
        }
    });

    server.start();

    try {
        String baseUrl = "http://127.0.0.1:"
                + server.getAddress().getPort();

        NominatimGeocodingClient client =
                new NominatimGeocodingClient(baseUrl);

        var firstResult = client.findCoordinates("Nablus");
        var secondResult = client.findCoordinates("Nablus");

        assertTrue(firstResult.isPresent());
        assertTrue(secondResult.isPresent());

        assertEquals(1, requestCount.get());

    } finally {
        server.stop(0);
    }
}

@Test
void cacheDoesNotExceedMaximumSize() throws Exception {
    HttpServer server = HttpServer.create(
            new InetSocketAddress("127.0.0.1", 0), 0
    );

    server.createContext("/search", exchange -> {
        byte[] body = """
                [{"lat":"32.2205316","lon":"35.2569374"}]
                """.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json"
        );
        exchange.sendResponseHeaders(200, body.length);

        try (var output = exchange.getResponseBody()) {
            output.write(body);
        }
    });

    server.start();

    try {
        String baseUrl = "http://127.0.0.1:"
                + server.getAddress().getPort();

        NominatimGeocodingClient client =
                new NominatimGeocodingClient(baseUrl);

        Field cacheField =
        NominatimGeocodingClient.class.getDeclaredField("cache");

cacheField.setAccessible(true);

@SuppressWarnings("unchecked")
Map<String, GeoCoordinates> cache =
        (Map<String, GeoCoordinates>) cacheField.get(client);

for (int i = 0; i < 501; i++) {
    cache.put(
            "village" + i,
            new GeoCoordinates(32.2205316, 35.2569374)
    );
}

      

        

        assertEquals(500, cache.size());
        assertTrue(!cache.containsKey("village0"));
        assertTrue(cache.containsKey("village500"));

    } finally {
        server.stop(0);
    }
}

@Test
void returnsEmptyWhenApiReturnsInvalidJson() throws Exception {
    HttpServer server = HttpServer.create(
        new InetSocketAddress("127.0.0.1", 0), 0
    );

    server.createContext("/search", exchange -> {
        byte[] body = "invalid json".getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, body.length);

        try (var output = exchange.getResponseBody()) {
            output.write(body);
        }
    });

    server.start();

    try {
        String baseUrl = "http://127.0.0.1:"
                + server.getAddress().getPort();

        NominatimGeocodingClient client =
                new NominatimGeocodingClient(baseUrl);

        assertTrue(client.findCoordinates("Nablus").isEmpty());
    } finally {
        server.stop(0);
    }
}

@Test
void waitsAtLeastOneSecondBetweenApiRequests() throws Exception {
    HttpServer server = HttpServer.create(
            new InetSocketAddress("127.0.0.1", 0), 0);

    java.util.List<Long> requestTimes =
            new java.util.concurrent.CopyOnWriteArrayList<>();

    server.createContext("/search", exchange -> {
        requestTimes.add(System.nanoTime());

        byte[] body = """
                [{"lat":"32.2205316","lon":"35.2569374"}]
                """.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json");
        exchange.sendResponseHeaders(200, body.length);

        try (var output = exchange.getResponseBody()) {
            output.write(body);
        }
    });

    server.start();

    try {
        String baseUrl = "http://127.0.0.1:"
                + server.getAddress().getPort();

        NominatimGeocodingClient client =
                new NominatimGeocodingClient(baseUrl);

        assertTrue(client.findCoordinates("Nablus").isPresent());
        assertTrue(client.findCoordinates("Ramallah").isPresent());

        assertEquals(2, requestTimes.size());

        long elapsedMillis = java.util.concurrent.TimeUnit.NANOSECONDS
                .toMillis(requestTimes.get(1) - requestTimes.get(0));

        assertTrue(elapsedMillis >= 950,
                "Expected at least about one second between requests");
    } finally {
        server.stop(0);
    }
}


    @Test
    void returnsEmptyWhenApiReadTimesOut() throws Exception {
        AtomicInteger requestCount = new AtomicInteger();

        var release = new java.util.concurrent.CountDownLatch(1);

        HttpServer server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 0), 0
        );

        server.createContext("/search", exchange -> {
            requestCount.incrementAndGet();

            try {
                release.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                exchange.close();
            }
        });

        server.start();

        try {
            String baseUrl = "http://127.0.0.1:"
                    + server.getAddress().getPort();

            NominatimGeocodingClient client =
                    new NominatimGeocodingClient(baseUrl);

            org.junit.jupiter.api.Assertions.assertTimeoutPreemptively(
                    java.time.Duration.ofSeconds(15),
                    () -> assertTrue(
                            client.findCoordinates("Nablus").isEmpty()
                    )
            );

            assertEquals(1, requestCount.get());

        } finally {
            release.countDown();
            server.stop(0);
        }
    }

    @Test
    void returnsEmptyWithoutRetryWhenApiReturns429() throws Exception {
        AtomicInteger requestCount = new AtomicInteger();

        HttpServer server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 0), 0
        );

        server.createContext("/search", exchange -> {
            requestCount.incrementAndGet();
            exchange.getResponseHeaders().set("Retry-After", "60");
            exchange.sendResponseHeaders(429, -1);
            exchange.close();
        });

        server.start();

        try {
            String baseUrl = "http://127.0.0.1:"
                    + server.getAddress().getPort();

            NominatimGeocodingClient client =
                    new NominatimGeocodingClient(baseUrl);

            assertTrue(client.findCoordinates("Nablus").isEmpty());
            assertEquals(1, requestCount.get());

        } finally {
            server.stop(0);
        }
    }

}