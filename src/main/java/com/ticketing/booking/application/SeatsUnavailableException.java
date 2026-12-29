package com.ticketing.booking.application;

public class SeatsUnavailableException extends RuntimeException {

    public SeatsUnavailableException() {
        super("One or more of the requested seats are already taken");
    }
}
