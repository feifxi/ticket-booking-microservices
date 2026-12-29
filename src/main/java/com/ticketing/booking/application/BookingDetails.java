package com.ticketing.booking.application;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.ticketing.booking.domain.BookedSeat;
import com.ticketing.booking.domain.Booking;
import com.ticketing.booking.domain.BookingStatus;

/** What the service returns. Create it inside the transaction, so the entity itself never leaves. */
public record BookingDetails(
        UUID id,
        UUID eventId,
        UUID customerId,
        BookingStatus status,
        Instant expiresAt,
        BigDecimal totalPrice,
        List<BookedSeat> seats) {

    static BookingDetails from(Booking booking) {
        return new BookingDetails(
                booking.getId(),
                booking.getEventId(),
                booking.getCustomerId(),
                booking.getStatus(),
                booking.getExpiresAt(),
                booking.getTotalPrice(),
                List.copyOf(booking.getSeats()));
    }
}
