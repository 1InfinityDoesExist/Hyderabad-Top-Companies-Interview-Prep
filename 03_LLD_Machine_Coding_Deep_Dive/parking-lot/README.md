# parking-lot

Companion code for Chapter 3, "Design a Parking Lot". This is the canonical machine-coding
warm-up: the interviewer is not checking whether you can model a car, they are checking whether
your pricing rule is pluggable and whether two cars can race for the last spot without both
getting it.

## Key classes

### `VehicleType`, `Vehicle`, `ParkingSpot`
The vocabulary of the domain. `VehicleType` is an enum because the set of sizes is fixed and
closed; using it as the key type lets `Level` store its free lists in an `EnumMap`, which is an
array lookup rather than a hash lookup. `Vehicle` and `ParkingSpot` are immutable value holders —
every field is `final` and there are no setters, so they can be shared across threads freely.

### `FeeStrategy` / `HourlyFeeStrategy`
The Strategy pattern, and the single most important seam in this design. Pricing is the thing
that changes: flat rate today, hourly tomorrow, first-30-minutes-free the day after, weekend
surcharges after that. Keeping it behind a one-method interface means `ParkingLot` never grows an
`if (isWeekend)` branch. `HourlyFeeStrategy` rounds partial hours **up** and floors the result at
one hour, so a two-minute stay still bills a full hour — the classic "did you handle the partial
hour?" follow-up.

### `Ticket`
The receipt handed out at entry. It captures the spot, the vehicle and the entry `Instant`. Fee
calculation is deliberately *not* on the ticket: the ticket records facts, the strategy decides
money.

### `Level`
Owns the free-spot inventory for one floor, as a `Map<VehicleType, ConcurrentLinkedDeque<ParkingSpot>>`.
The deque choice is load-bearing:

- `allocate` is a single `poll()` — an atomic compare-and-swap on the head node. Two threads
  polling the same one-element deque cannot both receive the spot; one gets the node, the other
  gets `null`, which becomes `Optional.empty()`. No `synchronized` block is needed for the hot
  path.
- `release` uses `addFirst`, so a just-vacated spot goes back to the head and is handed out
  again immediately. That keeps the recently-used spots hot and makes the demo output stable.

### `ParkingLot`
The facade. `parkVehicle` walks levels in order and takes the first level that can satisfy the
vehicle type, returning `Optional<Ticket>` — an empty Optional is the "lot is full" answer, not
an exception, because a full lot is an expected outcome, not a programming error.
`activeTickets` is a `ConcurrentHashMap` keyed by spot id, and `exitVehicle` uses `remove` as its
atomic guard: whichever thread's `remove` returns non-null owns the exit, and a second exit for
the same spot gets `null` and fails fast with `IllegalStateException`. Ticket ids come from an
`AtomicLong`, so no two cars can be issued the same ticket number under load.

## Patterns used

- **Strategy** — `FeeStrategy` for pricing.
- **Facade** — `ParkingLot` hides level/spot bookkeeping behind park/exit.
- **Optional-as-outcome** — full lot and missing ticket are modelled explicitly.
- **Lock-free concurrency** — `ConcurrentLinkedDeque.poll`, `ConcurrentHashMap.remove`,
  `AtomicLong.incrementAndGet` instead of a global lock on the lot.

## Edge cases demonstrated

1. **Type-aware allocation** — a `LARGE` vehicle is never given a `COMPACT` spot.
2. **Lot full** — parking a fifth car when all compact spots are taken returns
   `Optional.empty`, printed as `Optional.empty` / `isPresent = false`.
3. **Partial-hour billing** — a car that parks and leaves in milliseconds is still billed one
   full hour (`fee = 40.00`).
4. **Spot reuse** — after `exitVehicle`, the free-compact count goes back from 0 to 1.
5. **The race** — two threads released simultaneously by a `CountDownLatch` both call
   `parkVehicle` for the *one* remaining compact spot. Exactly one gets a ticket; the demo
   asserts and prints `exactly one winner = true`.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.parkinglot.ParkingLotDemo
```

`ParkingLotDemo` builds a one-level lot (1 motorcycle, 2 compact, 1 large spot), parks four
vehicles, shows an overflow returning an empty Optional, exits one car and prints the computed
fee, then spins up a second single-spot lot and races two threads for it.
