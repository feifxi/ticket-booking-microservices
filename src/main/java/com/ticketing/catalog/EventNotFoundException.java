package com.ticketing.catalog;

import java.util.UUID;

public class EventNotFoundException extends RuntimeException {

    public EventNotFoundException(UUID eventId) {
        super("Event %s does not exist".formatted(eventId));
    }
}
