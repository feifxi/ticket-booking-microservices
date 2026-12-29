package com.ticketing.booking;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import com.ticketing.support.IntegrationTest;
import com.ticketing.support.TicketingApi.BookedSeatJson;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@Disabled("Task 2: remove this line to start")
class HoldSeatsIT extends IntegrationTest {

    private final UUID customer = UUID.randomUUID();

    @Test
    void holdsSeatsForTheConfiguredTime() {
        var event = newEvent(3);
        var seats = seatIds(event).subList(0, 2);

        var held = api.hold(event, customer, seats);

        assertThat(held.status()).as(held.raw()).isEqualTo(201);
        var booking = held.body();
        assertThat(booking.status()).isEqualTo("HELD");
        assertThat(booking.customerId()).isEqualTo(customer);
        assertThat(booking.expiresAt()).isEqualTo(clock.instant().plus(HOLD_DURATION));
        assertThat(booking.totalPrice()).isEqualByComparingTo("100.00");
        assertThat(booking.seats()).extracting(BookedSeatJson::seatId).containsExactlyInAnyOrderElementsOf(seats);
    }

    @Test
    void readsABookingBack() {
        var event = newEvent(2);
        var held = api.hold(event, customer, seatIds(event));
        assertThat(held.status()).as(held.raw()).isEqualTo(201);

        var found = api.booking(held.body().id());

        assertThat(found.status()).as(found.raw()).isEqualTo(200);
        assertThat(found.body()).usingRecursiveComparison().ignoringCollectionOrder().isEqualTo(held.body());
    }

    @Test
    void refusesASeatThatIsAlreadyHeld() {
        var event = newEvent(1);
        assertThat(api.hold(event, customer, seatIds(event)).status()).isEqualTo(201);

        assertThat(api.hold(event, UUID.randomUUID(), seatIds(event)).status()).isEqualTo(409);
    }

    @Test
    void holdsAllSeatsOrNone() {
        var event = newEvent(2);
        var first = seatIds(event).get(0);
        var second = seatIds(event).get(1);
        assertThat(api.hold(event, customer, List.of(second)).status()).isEqualTo(201);

        assertThat(api.hold(event, UUID.randomUUID(), List.of(first, second)).status()).isEqualTo(409);

        assertThat(api.hold(event, UUID.randomUUID(), List.of(first)).status())
                .as("the first seat must still be free").isEqualTo(201);
    }

    @Test
    void rejectsInvalidSeatSelections() {
        var event = newEvent(7);
        var seats = seatIds(event);

        assertThat(api.hold(event, customer, List.of()).status()).isEqualTo(400);
        assertThat(api.hold(event, customer, seats).status()).as("seven seats").isEqualTo(400);
        assertThat(api.hold(event, customer, List.of(seats.get(0), seats.get(0))).status())
                .as("same seat twice").isEqualTo(400);
    }

    @Test
    void returnsNotFoundForUnknownThings() {
        var event = newEvent(1);
        var seatOfAnotherEvent = seatIds(newEvent(1));

        assertThat(api.hold(UUID.randomUUID(), customer, seatIds(event)).status()).as("event").isEqualTo(404);
        assertThat(api.hold(event, customer, seatOfAnotherEvent).status()).as("seat").isEqualTo(404);
        assertThat(api.booking(UUID.randomUUID()).status()).as("booking").isEqualTo(404);
    }

    @Test
    void refusesAnEventThatHasStarted() {
        var event = api.scheduleEvent(clock.instant().plus(Duration.ofHours(1)), 1, "10.00").body().id();
        clock.advance(Duration.ofHours(1));

        assertThat(api.hold(event, customer, seatIds(event)).status()).isEqualTo(409);
    }
}
