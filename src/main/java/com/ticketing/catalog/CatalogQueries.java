package com.ticketing.catalog;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * The only way other modules read the catalog. When Catalog becomes its own service, the implementation
 * turns into an HTTP client and callers stay the same.
 */
public interface CatalogQueries {

    /** @throws EventNotFoundException if there is no such event */
    EventInfo getEvent(UUID eventId);

    /** Returns the seats that exist for this event. Unknown ids are left out, so compare sizes to detect them. */
    List<SeatInfo> findSeats(UUID eventId, Collection<UUID> seatIds);
}
