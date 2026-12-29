package com.ticketing.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.UUID;

import com.ticketing.support.IntegrationTest;
import com.ticketing.support.TicketingApi.SeatJson;

import org.junit.jupiter.api.Test;

class CatalogIT extends IntegrationTest {

    @Test
    void schedulesAnEventWithSeats() {
        var startsAt = clock.instant().plus(Duration.ofDays(7));

        var created = api.scheduleEvent(startsAt, 10, "49.90");

        assertThat(created.status()).as(created.raw()).isEqualTo(201);
        var eventId = created.body().id();
        assertThat(api.event(eventId).body().startsAt()).isEqualTo(startsAt);
        assertThat(api.seats(eventId).body())
                .hasSize(10)
                .allSatisfy(seat -> assertThat(seat.price()).isEqualByComparingTo("49.90"))
                .extracting(SeatJson::label).startsWith("A-1", "A-2");
    }

    @Test
    void rejectsAnEventInThePast() {
        assertThat(api.scheduleEvent(clock.instant().minusSeconds(1), 1, "10.00").status()).isEqualTo(400);
    }

    @Test
    void rejectsMalformedInput() {
        var result = api.scheduleEvent(clock.instant().plusSeconds(60), 0, "10.00");

        assertThat(result.status()).as(result.raw()).isEqualTo(400);
    }

    @Test
    void returnsNotFoundForAnUnknownEvent() {
        assertThat(api.event(UUID.randomUUID()).status()).isEqualTo(404);
        assertThat(api.seats(UUID.randomUUID()).status()).isEqualTo(404);
    }
}
