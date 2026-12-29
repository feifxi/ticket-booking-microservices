package com.ticketing.catalog.domain;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "catalog_seat")
public class Seat {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Event event;

    private String rowLabel;
    private int seatNumber;
    private BigDecimal price;

    protected Seat() {
        // for JPA
    }

    Seat(Event event, String rowLabel, int seatNumber, BigDecimal price) {
        this.id = UUID.randomUUID();
        this.event = event;
        this.rowLabel = rowLabel;
        this.seatNumber = seatNumber;
        this.price = price;
    }

    public UUID getId() {
        return id;
    }

    public String getLabel() {
        return rowLabel + "-" + seatNumber;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
