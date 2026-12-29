package com.ticketing.catalog.application;

import java.time.Clock;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import com.ticketing.catalog.CatalogQueries;
import com.ticketing.catalog.EventInfo;
import com.ticketing.catalog.EventNotFoundException;
import com.ticketing.catalog.SeatInfo;
import com.ticketing.catalog.domain.Event;
import com.ticketing.catalog.domain.EventRepository;
import com.ticketing.catalog.domain.Seat;
import com.ticketing.catalog.domain.SeatRepository;
import com.ticketing.catalog.domain.SeatRow;

import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Use cases only: load, delegate to the domain, save. It returns records, so entities never leave the transaction. */
@Service
@Transactional(readOnly = true)
public class CatalogService implements CatalogQueries {

    private static final Limit MAX_LISTED_EVENTS = Limit.of(50);

    private final EventRepository events;
    private final SeatRepository seats;
    private final Clock clock;

    CatalogService(EventRepository events, SeatRepository seats, Clock clock) {
        this.events = events;
        this.seats = seats;
        this.clock = clock;
    }

    @Transactional
    public EventInfo scheduleEvent(String name, String venue, Instant startsAt, List<SeatRow> rows) {
        var event = events.save(Event.schedule(name, venue, startsAt, rows, clock.instant()));
        return toInfo(event);
    }

    public List<EventInfo> upcomingEvents() {
        return events.findByStartsAtAfterOrderByStartsAt(clock.instant(), MAX_LISTED_EVENTS).stream()
                .map(CatalogService::toInfo)
                .toList();
    }

    public List<SeatInfo> seatsOf(UUID eventId) {
        if (!events.existsById(eventId)) {
            throw new EventNotFoundException(eventId);
        }
        return seats.findByEventIdOrderByRowLabelAscSeatNumberAsc(eventId).stream()
                .map(CatalogService::toInfo)
                .toList();
    }

    @Override
    public EventInfo getEvent(UUID eventId) {
        return events.findById(eventId)
                .map(CatalogService::toInfo)
                .orElseThrow(() -> new EventNotFoundException(eventId));
    }

    @Override
    public List<SeatInfo> findSeats(UUID eventId, Collection<UUID> seatIds) {
        return seats.findByEventIdAndIdIn(eventId, seatIds).stream()
                .map(CatalogService::toInfo)
                .toList();
    }

    private static EventInfo toInfo(Event event) {
        return new EventInfo(event.getId(), event.getName(), event.getVenue(), event.getStartsAt());
    }

    private static SeatInfo toInfo(Seat seat) {
        return new SeatInfo(seat.getId(), seat.getLabel(), seat.getPrice());
    }
}
