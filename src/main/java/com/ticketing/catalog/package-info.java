/**
 * Events and their seats: what exists and what it costs. It does not know which seats are taken; Booking owns that.
 *
 * <p>Only types in this package are visible to other modules. Sub-packages are internal, and
 * {@code ModularityTests} fails the build if another module reaches into them.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Catalog", allowedDependencies = {})
package com.ticketing.catalog;
