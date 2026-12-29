package com.ticketing.catalog.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * Aggregate root: seats are only created through their event, so an event can never exist in an invalid state.
 */
@Entity
@Table(name = "catalog_event")
public class Event {

    @Id
    private UUID id;

    /** Besides optimistic locking, a null version tells Spring Data the entity is new, which avoids a SELECT on save. */
    @Version
    private Long version;

    private String name;
    private String venue;
    private Instant startsAt;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL)
    private List<Seat> seats = new ArrayList<>();

    protected Event() {
        // for JPA
    }

    public static Event schedule(String name, String venue, Instant startsAt, List<SeatRow> rows, Instant now) {
        if (!startsAt.isAfter(now)) {
            throw new InvalidEventException("An event must start in the future");
        }
        if (rows.isEmpty()) {
            throw new InvalidEventException("An event needs at least one row of seats");
        }
        var event = new Event();
        event.id = UUID.randomUUID();
        event.name = name;
        event.venue = venue;
        event.startsAt = startsAt;
        var labels = new HashSet<String>();
        for (var row : rows) {
            if (!labels.add(row.label())) {
                throw new InvalidEventException("Row %s is listed twice".formatted(row.label()));
            }
            for (int number = 1; number <= row.seatCount(); number++) {
                event.seats.add(new Seat(event, row.label(), number, row.price()));
            }
        }
        return event;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getVenue() {
        return venue;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public List<Seat> getSeats() {
        return Collections.unmodifiableList(seats);
    }
}
