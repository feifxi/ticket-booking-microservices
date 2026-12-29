package com.ticketing.support;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

/** Calls the running application over HTTP. It has its own types, so an accidental API change breaks a test. */
public class TicketingApi {

    public record EventJson(UUID id, String name, String venue, Instant startsAt) {
    }

    public record SeatJson(UUID id, String label, BigDecimal price) {
    }

    public record BookedSeatJson(UUID seatId, String label, BigDecimal price) {
    }

    public record BookingJson(UUID id, UUID eventId, UUID customerId, String status, Instant expiresAt,
            BigDecimal totalPrice, List<BookedSeatJson> seats) {
    }

    /** {@code body} is null unless the status is 2xx; {@code raw} always has the response text. */
    public record Result<T>(int status, T body, String raw) {
    }

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private final RestClient http;

    public TicketingApi(int port) {
        this.http = RestClient.create("http://localhost:" + port);
    }

    public Result<EventJson> scheduleEvent(Instant startsAt, int seatCount, String price) {
        return call(HttpMethod.POST, "/api/events", Map.of(
                "name", "Spring Night",
                "venue", "City Hall",
                "startsAt", startsAt.toString(),
                "rows", List.of(Map.of("label", "A", "seatCount", seatCount, "price", price))), EventJson.class);
    }

    public Result<EventJson> event(UUID eventId) {
        return call(HttpMethod.GET, "/api/events/" + eventId, null, EventJson.class);
    }

    public Result<SeatJson[]> seats(UUID eventId) {
        return call(HttpMethod.GET, "/api/events/" + eventId + "/seats", null, SeatJson[].class);
    }

    public Result<BookingJson> hold(UUID eventId, UUID customerId, List<UUID> seatIds) {
        return call(HttpMethod.POST, "/api/bookings",
                Map.of("eventId", eventId, "customerId", customerId, "seatIds", seatIds), BookingJson.class);
    }

    public Result<BookingJson> booking(UUID bookingId) {
        return call(HttpMethod.GET, "/api/bookings/" + bookingId, null, BookingJson.class);
    }

    public Result<BookingJson> confirm(UUID bookingId) {
        return call(HttpMethod.POST, "/api/bookings/" + bookingId + "/confirm", null, BookingJson.class);
    }

    private <T> Result<T> call(HttpMethod method, String path, Object body, Class<T> type) {
        var request = http.method(method).uri(path);
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).body(body);
        }
        return request.exchange((req, response) -> {
            var raw = new String(response.getBody().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            var status = response.getStatusCode();
            return new Result<>(status.value(), status.is2xxSuccessful() ? JSON.readValue(raw, type) : null, raw);
        });
    }
}
