package com.ticketing.booking.application;

import java.util.UUID;

public class BookingNotFoundException extends RuntimeException {

    public BookingNotFoundException(UUID bookingId) {
        super("Booking %s does not exist".formatted(bookingId));
    }
}
