package com.ticketing.booking;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

import com.ticketing.support.IntegrationTest;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@Disabled("Task 3: remove this line to start")
class SeatContentionIT extends IntegrationTest {

    @Test
    void oneHundredCustomersRaceForOneSeat() throws Exception {
        var event = newEvent(1);
        var seat = seatIds(event);

        var statuses = inParallel(IntStream.range(0, 100)
                .<Callable<Integer>>mapToObj(i -> () -> api.hold(event, UUID.randomUUID(), seat).status())
                .toList());

        assertThat(statuses).as("exactly one winner").containsOnlyOnce(201);
        assertThat(statuses).as("everyone else gets a clean 409").containsOnly(201, 409);
    }

    @Test
    void overlappingRequestsInOppositeOrderNeverFailWithAServerError() throws Exception {
        for (int round = 0; round < 20; round++) {
            var event = newEvent(6);
            var seats = seatIds(event);
            var reversed = new ArrayList<>(seats);
            Collections.reverse(reversed);

            var statuses = inParallel(IntStream.range(0, 8)
                    .<Callable<Integer>>mapToObj(i -> () ->
                            api.hold(event, UUID.randomUUID(), i % 2 == 0 ? seats : reversed).status())
                    .toList());

            assertThat(statuses).as("round %d", round).containsOnlyOnce(201).containsOnly(201, 409);
        }
    }

    private static <T> List<T> inParallel(List<Callable<T>> calls) throws Exception {
        var start = new CountDownLatch(1);
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = new ArrayList<Future<T>>();
            for (var call : calls) {
                futures.add(executor.submit(() -> {
                    start.await();
                    return call.call();
                }));
            }
            start.countDown();
            var results = new ArrayList<T>();
            for (var future : futures) {
                results.add(future.get());
            }
            return results;
        }
    }
}
