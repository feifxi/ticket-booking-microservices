package com.ticketing.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import com.ticketing.booking.domain.BookedSeat;
import com.ticketing.booking.domain.Booking;
import com.ticketing.booking.domain.BookingStatus;
import com.ticketing.booking.domain.HoldExpiredException;
import com.ticketing.booking.domain.InvalidBookingException;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@Disabled("Task 1: remove this line to start")
class BookingTest {

    private static final Instant NOW = Instant.parse("2030-01-01T10:00:00Z");
    private static final Duration TEN_MINUTES = Duration.ofMinutes(10);
    private static final Instant DEADLINE = NOW.plus(TEN_MINUTES);

    @Test
    void startsAsAHoldWithADeadline() {
        var eventId = UUID.randomUUID();
        var customerId = UUID.randomUUID();
        var seats = seats(2);

        var booking = Booking.hold(eventId, customerId, seats, NOW, TEN_MINUTES);

        assertThat(booking.getId()).isNotNull();
        assertThat(booking.getEventId()).isEqualTo(eventId);
        assertThat(booking.getCustomerId()).isEqualTo(customerId);
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.HELD);
        assertThat(booking.getExpiresAt()).isEqualTo(DEADLINE);
        assertThat(booking.getSeats()).containsExactlyInAnyOrderElementsOf(seats);
    }

    @Test
    void addsUpTheSeatPrices() {
        var seats = List.of(seat("19.99"), seat("0.01"), seat("30.00"));

        var booking = Booking.hold(UUID.randomUUID(), UUID.randomUUID(), seats, NOW, TEN_MINUTES);

        assertThat(booking.getTotalPrice()).isEqualByComparingTo("50.00");
    }

    @Test
    void allowsOneToSixSeats() {
        assertThat(held(1).getSeats()).hasSize(1);
        assertThat(held(6).getSeats()).hasSize(6);
        assertThatThrownBy(() -> held(0)).isInstanceOf(InvalidBookingException.class);
        assertThatThrownBy(() -> held(7)).isInstanceOf(InvalidBookingException.class);
    }

    @Test
    void rejectsTheSameSeatTwice() {
        var seat = seat("10.00");

        assertThatThrownBy(() -> Booking.hold(
                UUID.randomUUID(), UUID.randomUUID(), List.of(seat, seat), NOW, TEN_MINUTES))
                .isInstanceOf(InvalidBookingException.class);
    }

    @Test
    void canBeConfirmedUntilJustBeforeTheDeadline() {
        var booking = held(1);

        booking.confirm(DEADLINE.minusNanos(1));

        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void cannotBeConfirmedAtTheDeadline() {
        var booking = held(1);

        assertThatThrownBy(() -> booking.confirm(DEADLINE)).isInstanceOf(HoldExpiredException.class);
        assertThat(booking.getStatus()).isNotEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void cannotBeConfirmedAfterExpiring() {
        var booking = held(1);
        booking.expire(DEADLINE);

        assertThatThrownBy(() -> booking.confirm(DEADLINE)).isInstanceOf(HoldExpiredException.class);
    }

    @Test
    void confirmingAgainChangesNothingEvenAfterTheDeadline() {
        var booking = held(1);
        booking.confirm(NOW);

        booking.confirm(DEADLINE.plusSeconds(60));

        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void expiresOnlyOnceOverdue() {
        var booking = held(1);

        booking.expire(DEADLINE.minusNanos(1));
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.HELD);

        booking.expire(DEADLINE);
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.EXPIRED);
    }

    @Test
    void neverExpiresOnceConfirmed() {
        var booking = held(1);
        booking.confirm(NOW);

        booking.expire(DEADLINE);

        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
    }

    private static Booking held(int seatCount) {
        return Booking.hold(UUID.randomUUID(), UUID.randomUUID(), seats(seatCount), NOW, TEN_MINUTES);
    }

    private static List<BookedSeat> seats(int count) {
        return IntStream.range(0, count).mapToObj(i -> seat("10.00")).toList();
    }

    private static BookedSeat seat(String price) {
        var id = UUID.randomUUID();
        return new BookedSeat(id, "seat-" + id, new BigDecimal(price));
    }
}
