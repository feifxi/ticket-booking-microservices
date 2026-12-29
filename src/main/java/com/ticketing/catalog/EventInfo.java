package com.ticketing.catalog;

import java.time.Instant;
import java.util.UUID;

public record EventInfo(UUID id, String name, String venue, Instant startsAt) {
}
