# Stage 1: never sell a seat twice

Catalog is finished and is your reference for structure and style. In Booking, the HTTP layer, the contracts and
the tests exist. The logic is yours.

**Stage goal:** 100 customers request the same seat at once, exactly one gets it, and the other 99 get a clean
`409 Conflict`.

## Rules

1. A customer can hold 1 to 6 different seats of one event, for 10 minutes.
2. A hold gets all requested seats or none of them.
3. A seat belongs to at most one active booking. HELD (not overdue) and CONFIRMED bookings are active.
4. A hold is overdue from the instant `expiresAt`, and can no longer be confirmed then.
5. Confirming twice is safe, because clients retry.
6. Seats cannot be booked once the event has started.
7. The booking keeps the label and price each seat had when it was held.

## How to work

Each task is one branch and one small pull request:

1. Remove the `@Disabled` line from the task's test class and watch it fail.
2. Make it pass, then clean up.
3. Run `./mvnw verify`, commit, and ask for a review.

This way `main` always stays green.

## Tasks

### Task 1: the Booking aggregate

**Test:** `BookingTest` · **Code:** `booking/domain/Booking.java`

Plain Java, without Spring or a database. All rules about a single booking belong here, not in the service.

### Task 2: hold seats and store them

**Test:** `HoldSeatsIT` · **Code:** a Flyway migration `V2__...sql`, the entity mapping, a repository,
`BookingService.hold` and `get`

Read the seats through `CatalogQueries`. You may change `BookedSeat` to map it. A simple availability check is
enough to pass this task, and task 3 shows why it isn't enough in production.

### Task 3: survive the rush

**Test:** `SeatContentionIT` · **Code:** `BookingService.hold`, and probably your migration

Before you fix it, run the test and explain why it fails. There are several valid designs. Compare at least two,
then record your choice as `docs/adr/0003-...md`, including what you rejected and why.

<details>
<summary>Questions to help you compare</summary>

- Which component can guarantee uniqueness when two requests run at the same moment, or on two servers?
- What does your solution do to throughput when everybody wants the same event?
- Two requests want the same seats in opposite order. What does each one wait for?
- At what point in the transaction does a conflict surface, and as which exception?

</details>

### Task 4: confirm

**Test:** `ConfirmBookingIT` · **Code:** `BookingService.confirm`

Think about a confirmation and an expiry of the same booking happening at the same moment.

### Task 5: expire holds

**Test:** `HoldExpiryIT` · **Code:** `BookingService.expireOverdueHolds` and a scheduled job that calls it

The last test is the tricky one: an overdue hold must not block the next customer even if the job hasn't run yet.
The tests don't cover the schedule itself, so check it by running the app with a short `booking.hold-duration`.

## Done when

- [ ] No `@Disabled` is left and `./mvnw verify` passes
- [ ] Jenkins is green on `main`
- [ ] ADR 3 explains how double booking is prevented
- [ ] You can explain what happens if two instances of the app run at the same time
