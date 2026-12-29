package com.ticketing.catalog.web;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import com.ticketing.catalog.EventInfo;
import com.ticketing.catalog.SeatInfo;
import com.ticketing.catalog.application.CatalogService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events")
class EventController {

    private final CatalogService catalog;

    EventController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @PostMapping
    ResponseEntity<EventInfo> schedule(@Valid @RequestBody ScheduleEventRequest request) {
        var event = catalog.scheduleEvent(
                request.name(), request.venue(), request.startsAt(), request.toSeatRows());
        return ResponseEntity.created(URI.create("/api/events/" + event.id())).body(event);
    }

    @GetMapping
    List<EventInfo> upcoming() {
        return catalog.upcomingEvents();
    }

    @GetMapping("/{eventId}")
    EventInfo get(@PathVariable UUID eventId) {
        return catalog.getEvent(eventId);
    }

    @GetMapping("/{eventId}/seats")
    List<SeatInfo> seats(@PathVariable UUID eventId) {
        return catalog.seatsOf(eventId);
    }
}
