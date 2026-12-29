package com.ticketing.catalog.domain;

import java.math.BigDecimal;

/** A row of seats sharing one price, for example row A with seats 1 to 20. */
public record SeatRow(String label, int seatCount, BigDecimal price) {
}
