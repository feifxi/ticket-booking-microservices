package com.ticketing.support;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import com.ticketing.TestcontainersConfiguration;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;

/**
 * Starts the whole application against a real PostgreSQL. All subclasses share one context, and each test
 * creates its own event, so nothing needs cleaning up.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "booking.hold-duration=10m")
@Import({TestcontainersConfiguration.class, IntegrationTest.ClockOverride.class})
public abstract class IntegrationTest {

    protected static final Duration HOLD_DURATION = Duration.ofMinutes(10);

    @LocalServerPort
    private int port;

    @Autowired
    protected TestClock clock;

    protected TicketingApi api;

    @BeforeEach
    void createApiClient() {
        api = new TicketingApi(port);
    }

    protected UUID newEvent(int seatCount) {
        return api.scheduleEvent(clock.instant().plus(Duration.ofDays(30)), seatCount, "50.00").body().id();
    }

    protected List<UUID> seatIds(UUID eventId) {
        return Arrays.stream(api.seats(eventId).body()).map(TicketingApi.SeatJson::id).toList();
    }

    static class ClockOverride {

        @Bean
        @Primary
        TestClock testClock() {
            return new TestClock();
        }
    }
}
