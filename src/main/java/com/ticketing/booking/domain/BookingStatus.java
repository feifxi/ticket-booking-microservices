package com.ticketing.booking.domain;

/**
 * <pre>
 * HELD ──confirm──▶ CONFIRMED
 *   └────expire───▶ EXPIRED
 * </pre>
 */
public enum BookingStatus {
    HELD, CONFIRMED, EXPIRED
}
