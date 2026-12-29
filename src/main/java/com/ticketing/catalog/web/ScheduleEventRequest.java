package com.ticketing.catalog.web;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.ticketing.catalog.domain.SeatRow;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Annotations check the shape of the input. Business rules live in the domain. */
record ScheduleEventRequest(
        @NotBlank @Size(max = 200) String name,
        @NotBlank @Size(max = 200) String venue,
        @NotNull Instant startsAt,
        @NotEmpty @Size(max = 50) List<@Valid @NotNull Row> rows) {

    record Row(
            @NotBlank @Size(max = 5) String label,
            @Positive @Max(100) int seatCount,
            @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal price) {
    }

    List<SeatRow> toSeatRows() {
        return rows.stream().map(row -> new SeatRow(row.label(), row.seatCount(), row.price())).toList();
    }
}
