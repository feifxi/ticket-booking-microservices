package com.ticketing.booking.application;

import java.util.UUID;

public class UnknownSeatsException extends RuntimeException {

    public UnknownSeatsException(UUID eventId) {
        super("Some of the requested seats do not belong to event %s".formatted(eventId));
    }
}
