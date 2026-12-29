# 2. Modules do not share tables

**Status:** accepted

## Context

Both modules use the same database, so Booking could join Catalog's tables or add foreign keys to them. That is
convenient now, and it is what usually makes a monolith hard to split later.

## Decision

Each module owns its tables. Other modules refer to its data by id only and read it through its public API, such
as `CatalogQueries`. Booking stores its own copy of the seat label and price.

## Consequences

- Catalog can become a service without a database migration in Booking.
- A price change never alters an existing booking.
- The database cannot check references between modules, so Booking has to validate seat ids itself.
