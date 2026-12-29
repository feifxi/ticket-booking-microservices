package com.ticketing.booking;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import com.ticketing.support.IntegrationTest;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@Disabled("Task 4: remove this line to start")
class ConfirmBookingIT extends IntegrationTest {

    @Test
    void confirmsAHeldBooking() {
        var booking = holdOneSeat(newEvent(1));

        var confirmed = api.confirm(booking);

        assertThat(confirmed.status()).as(confirmed.raw()).isEqualTo(200);
        assertThat(api.booking(booking).body().status()).isEqualTo("CONFIRMED");
    }

    @Test
    void confirmingTwiceIsSafe() {
        var booking = holdOneSeat(newEvent(1));

        assertThat(api.confirm(booking).status()).isEqualTo(200);
        assertThat(api.confirm(booking).status()).isEqualTo(200);
    }

    @Test
    void refusesToConfirmAfterTheDeadline() {
        var booking = holdOneSeat(newEvent(1));
        clock.advance(HOLD_DURATION);

        assertThat(api.confirm(booking).status()).isEqualTo(409);
    }

    @Test
    void keepsTheSeatTakenLongAfterTheHoldWouldHaveExpired() {
        var event = newEvent(1);
        api.confirm(holdOneSeat(event));
        clock.advance(HOLD_DURATION.multipliedBy(2));

        assertThat(api.hold(event, UUID.randomUUID(), seatIds(event)).status()).isEqualTo(409);
    }

    @Test
    void returnsNotFoundForAnUnknownBooking() {
        assertThat(api.confirm(UUID.randomUUID()).status()).isEqualTo(404);
    }

    private UUID holdOneSeat(UUID event) {
        var held = api.hold(event, UUID.randomUUID(), seatIds(event));
        assertThat(held.status()).as(held.raw()).isEqualTo(201);
        return held.body().id();
    }
}
