package com.ticketing.catalog.domain;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SeatRepository extends JpaRepository<Seat, UUID> {

    List<Seat> findByEventIdOrderByRowLabelAscSeatNumberAsc(UUID eventId);

    List<Seat> findByEventIdAndIdIn(UUID eventId, Collection<UUID> ids);
}
