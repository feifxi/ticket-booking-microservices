package com.ticketing.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import com.ticketing.catalog.domain.Event;
import com.ticketing.catalog.domain.InvalidEventException;
import com.ticketing.catalog.domain.Seat;
import com.ticketing.catalog.domain.SeatRow;

import org.junit.jupiter.api.Test;

class EventTest {

    private static final Instant NOW = Instant.parse("2030-01-01T10:00:00Z");
    private static final Instant TOMORROW = NOW.plus(Duration.ofDays(1));

    @Test
    void numbersTheSeatsInEachRow() {
        var event = Event.schedule("Gig", "Arena", TOMORROW, List.of(row("A", 2), row("B", 1)), NOW);

        assertThat(event.getSeats()).extracting(Seat::getLabel).containsExactly("A-1", "A-2", "B-1");
    }

    @Test
    void rejectsAnEventThatStartsNow() {
        assertThatThrownBy(() -> Event.schedule("Gig", "Arena", NOW, List.of(row("A", 1)), NOW))
                .isInstanceOf(InvalidEventException.class);
    }

    @Test
    void rejectsTheSameRowTwice() {
        assertThatThrownBy(() -> Event.schedule("Gig", "Arena", TOMORROW, List.of(row("A", 1), row("A", 5)), NOW))
                .isInstanceOf(InvalidEventException.class);
    }

    private static SeatRow row(String label, int seats) {
        return new SeatRow(label, seats, new BigDecimal("25.00"));
    }
}
