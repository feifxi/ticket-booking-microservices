package com.ticketing.catalog;

import java.math.BigDecimal;
import java.util.UUID;

public record SeatInfo(UUID id, String label, BigDecimal price) {
}
