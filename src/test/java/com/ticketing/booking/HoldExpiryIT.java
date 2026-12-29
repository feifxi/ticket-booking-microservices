package com.ticketing.booking;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import com.ticketing.booking.application.BookingService;
import com.ticketing.support.IntegrationTest;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Disabled("Task 5: remove this line to start")
class HoldExpiryIT extends IntegrationTest {

    @Autowired
    private BookingService bookings;

    @Test
    void sweepExpiresOverdueHoldsAndFreesTheirSeats() {
        var event = newEvent(1);
        var overdue = holdAllSeats(event);
        clock.advance(HOLD_DURATION);

        bookings.expireOverdueHolds();

        assertThat(api.booking(overdue).body().status()).isEqualTo("EXPIRED");
        assertThat(api.hold(event, UUID.randomUUID(), seatIds(event)).status()).isEqualTo(201);
    }

    @Test
    void sweepLeavesActiveAndConfirmedBookingsAlone() {
        var confirmed = holdAllSeats(newEvent(1));
        api.confirm(confirmed);
        clock.advance(HOLD_DURATION.minusSeconds(1));
        var active = holdAllSeats(newEvent(1));
        clock.advance(HOLD_DURATION.minusSeconds(1));

        bookings.expireOverdueHolds();

        assertThat(api.booking(confirmed).body().status()).isEqualTo("CONFIRMED");
        assertThat(api.booking(active).body().status()).isEqualTo("HELD");
    }

    @Test
    void anOverdueHoldNeverBlocksTheNextCustomerEvenBeforeTheSweepRuns() {
        var event = newEvent(2);
        var tooSlow = holdAllSeats(event);
        clock.advance(HOLD_DURATION);

        var next = api.hold(event, UUID.randomUUID(), seatIds(event));

        assertThat(next.status()).as(next.raw()).isEqualTo(201);
        assertThat(api.confirm(tooSlow).status()).as("the first customer lost the seats").isEqualTo(409);
        assertThat(api.confirm(next.body().id()).status()).isEqualTo(200);
    }

    private UUID holdAllSeats(UUID event) {
        var held = api.hold(event, UUID.randomUUID(), seatIds(event));
        assertThat(held.status()).as(held.raw()).isEqualTo(201);
        return held.body().id();
    }
}
