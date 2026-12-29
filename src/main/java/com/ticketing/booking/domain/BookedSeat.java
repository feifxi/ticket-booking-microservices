package com.ticketing.booking.domain;

import java.math.BigDecimal;
import java.util.UUID;

/** A copy of the seat's label and price at booking time, so later catalog changes never alter a booking. */
public record BookedSeat(UUID seatId, String label, BigDecimal price) {
}
