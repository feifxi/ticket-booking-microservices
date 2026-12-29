package com.ticketing.booking.application;

import java.util.UUID;

public class EventAlreadyStartedException extends RuntimeException {

    public EventAlreadyStartedException(UUID eventId) {
        super("Event %s has already started".formatted(eventId));
    }
}
