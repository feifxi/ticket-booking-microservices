package com.ticketing.booking.web;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/** The customer id comes from the request body only until stage 4, when it comes from the access token. */
record HoldSeatsRequest(
        @NotNull UUID eventId,
        @NotNull UUID customerId,
        @NotEmpty List<@NotNull UUID> seatIds) {
}
