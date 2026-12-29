package com.ticketing.booking.domain;

import java.util.UUID;

public class HoldExpiredException extends RuntimeException {

    public HoldExpiredException(UUID bookingId) {
        super("The hold for booking %s has expired".formatted(bookingId));
    }
}
