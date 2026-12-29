package com.ticketing.booking.application;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

import com.ticketing.catalog.CatalogQueries;

import org.springframework.stereotype.Service;

/**
 * TASKS 2 to 5: implement these use cases. Keep the method signatures; the constructor and transaction
 * boundaries are yours to change.
 */
@Service
public class BookingService {

    private final CatalogQueries catalog;
    private final BookingProperties properties;
    private final Clock clock;

    BookingService(CatalogQueries catalog, BookingProperties properties, Clock clock) {
        this.catalog = catalog;
        this.properties = properties;
        this.clock = clock;
    }

    /**
     * Holds all requested seats, or none of them.
     *
     * @throws com.ticketing.catalog.EventNotFoundException if the event does not exist
     * @throws EventAlreadyStartedException if the event has started
     * @throws UnknownSeatsException if a seat does not belong to the event
     * @throws SeatsUnavailableException if another active booking has any of the seats
     */
    public BookingDetails hold(UUID eventId, UUID customerId, List<UUID> seatIds) {
        throw new UnsupportedOperationException("Tasks 2 and 3");
    }

    /** @throws BookingNotFoundException if there is no such booking */
    public BookingDetails get(UUID bookingId) {
        throw new UnsupportedOperationException("Task 2");
    }

    /**
     * Stands in for a successful payment until stage 2.
     *
     * @throws BookingNotFoundException if there is no such booking
     * @throws com.ticketing.booking.domain.HoldExpiredException if the customer was too late
     */
    public BookingDetails confirm(UUID bookingId) {
        throw new UnsupportedOperationException("Task 4");
    }

    /** Expires every overdue hold and frees its seats. Returns how many were expired. */
    public int expireOverdueHolds() {
        throw new UnsupportedOperationException("Task 5");
    }
}
