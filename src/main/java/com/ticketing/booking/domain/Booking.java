package com.ticketing.booking.domain;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * TASK 1: implement this aggregate as plain Java. TASK 2: map it to the database.
 *
 * <p>Keep the public methods, since the tests use them. Fields, constructors and everything else are up to you.
 */
public class Booking {

    public static final int MAX_SEATS = 6;

    /**
     * Starts a booking in status HELD.
     *
     * @throws InvalidBookingException if there are no seats, more than {@link #MAX_SEATS}, or duplicates
     */
    public static Booking hold(
            UUID eventId, UUID customerId, List<BookedSeat> seats, Instant now, Duration holdDuration) {
        throw new UnsupportedOperationException("Task 1");
    }

    /**
     * Confirms a held booking. Confirming a CONFIRMED booking again changes nothing, because clients retry.
     *
     * @throws HoldExpiredException if the hold has run out, whether or not it was already marked EXPIRED
     */
    public void confirm(Instant now) {
        throw new UnsupportedOperationException("Task 1");
    }

    /** Marks an overdue hold as EXPIRED. Does nothing if the hold is still valid or the booking is confirmed. */
    public void expire(Instant now) {
        throw new UnsupportedOperationException("Task 1");
    }

    public UUID getId() {
        throw new UnsupportedOperationException("Task 1");
    }

    public UUID getEventId() {
        throw new UnsupportedOperationException("Task 1");
    }

    public UUID getCustomerId() {
        throw new UnsupportedOperationException("Task 1");
    }

    public BookingStatus getStatus() {
        throw new UnsupportedOperationException("Task 1");
    }

    /** The first instant at which the hold is no longer valid. */
    public Instant getExpiresAt() {
        throw new UnsupportedOperationException("Task 1");
    }

    public List<BookedSeat> getSeats() {
        throw new UnsupportedOperationException("Task 1");
    }

    public BigDecimal getTotalPrice() {
        throw new UnsupportedOperationException("Task 1");
    }
}
