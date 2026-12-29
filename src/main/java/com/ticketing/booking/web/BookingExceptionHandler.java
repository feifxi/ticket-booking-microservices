package com.ticketing.booking.web;

import com.ticketing.booking.application.BookingNotFoundException;
import com.ticketing.booking.application.EventAlreadyStartedException;
import com.ticketing.booking.application.SeatsUnavailableException;
import com.ticketing.booking.application.UnknownSeatsException;
import com.ticketing.booking.domain.HoldExpiredException;
import com.ticketing.booking.domain.InvalidBookingException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class BookingExceptionHandler {

    @ExceptionHandler
    ProblemDetail handle(InvalidBookingException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler({BookingNotFoundException.class, UnknownSeatsException.class})
    ProblemDetail handleNotFound(RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({SeatsUnavailableException.class, HoldExpiredException.class, EventAlreadyStartedException.class})
    ProblemDetail handleConflict(RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }
}
