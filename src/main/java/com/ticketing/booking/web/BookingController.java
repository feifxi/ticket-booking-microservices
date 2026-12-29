package com.ticketing.booking.web;

import java.net.URI;
import java.util.UUID;

import com.ticketing.booking.application.BookingDetails;
import com.ticketing.booking.application.BookingService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
class BookingController {

    private final BookingService bookings;

    BookingController(BookingService bookings) {
        this.bookings = bookings;
    }

    @PostMapping
    ResponseEntity<BookingDetails> hold(@Valid @RequestBody HoldSeatsRequest request) {
        var booking = bookings.hold(request.eventId(), request.customerId(), request.seatIds());
        return ResponseEntity.created(URI.create("/api/bookings/" + booking.id())).body(booking);
    }

    @GetMapping("/{bookingId}")
    BookingDetails get(@PathVariable UUID bookingId) {
        return bookings.get(bookingId);
    }

    @PostMapping("/{bookingId}/confirm")
    BookingDetails confirm(@PathVariable UUID bookingId) {
        return bookings.confirm(bookingId);
    }
}
