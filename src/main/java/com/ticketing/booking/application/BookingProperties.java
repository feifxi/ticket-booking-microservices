package com.ticketing.booking.application;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("booking")
public record BookingProperties(Duration holdDuration) {

    public BookingProperties {
        if (holdDuration == null || !holdDuration.isPositive()) {
            throw new IllegalArgumentException("booking.hold-duration must be a positive duration");
        }
    }
}
