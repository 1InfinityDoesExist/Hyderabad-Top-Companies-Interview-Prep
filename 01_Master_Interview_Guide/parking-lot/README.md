# parking-lot

A classic LLD (low-level design) exercise: a parking lot with typed spots, near-O(1)
allocation, the Strategy pattern for fee calculation, and a genuine concurrent-allocation race
resolved correctly.

## Key classes

- `VehicleType` — `MOTORCYCLE`, `COMPACT`, `LARGE`.
- `Vehicle` — an immutable record: `licensePlate` + `VehicleType`.
- `ParkingSpot` — a mutable domain object: `spotId`, its `VehicleType`, and an `occupied` flag
  toggled by `markOccupied()`/`markFree()`.
- `Level` — holds an `EnumMap<VehicleType, Deque<ParkingSpot>> freeSpotsByType`, one free-spot
  pool per vehicle type. `allocateSpot(type)` and `releaseSpot(spot)` are `Deque.poll()`/`push()`
  operations against the relevant pool — **O(1)**, not a linear scan over every spot on the
  level.
  - **Thread safety**: `allocateSpot`/`releaseSpot`/`freeSpotCount` all `synchronized` on the
    specific `Deque` instance for that vehicle type (not a single lock for the whole level, so
    allocating a `COMPACT` spot never blocks on `MOTORCYCLE` allocation traffic). `poll()` inside
    the synchronized block is what guarantees that two threads racing for the *same* pool can
    never both receive the same last spot — one thread's `poll()` happens-before the other's,
    and only one can observe the pool as non-empty for that final spot.
- `ParkingLot` — holds multiple `Level`s; `findAndAllocateSpot(type)` tries each level in turn
  (via a short-circuiting stream `findFirst()`) and returns the first successful allocation.
- `Ticket` — an immutable record: `ticketId`, `Vehicle`, assigned `ParkingSpot`, `entryTime`.
- `FeeStrategy` — the Strategy pattern's interface: `calculateFee(Duration parkedDuration)`.
- `HourlyRateFeeStrategy` — the one concrete strategy: rounds the parked duration up to the next
  full hour (minimum 1 hour) and multiplies by a configurable hourly rate.
- `PaymentCalculator` — takes a `FeeStrategy` (constructor injection, no hard-coded pricing
  logic) and computes the fee for a `Ticket` given an exit time.
- `ParkingLotDemo` — `main()`:
  - `demonstrateBasicParkingFlow()`: builds a level with 2 motorcycle, 2 compact, and 1 large
    spot, parks a motorcycle, backdates its `entryTime` by 90 minutes, computes the fee (90
    minutes rounds up to 2 billable hours), then releases the spot and shows the free count
    go back up.
  - `demonstrateConcurrentRaceForLastSpot()`: builds a level with **exactly one** free compact
    spot, then starts two threads (`vehicle-A`, `vehicle-B`) gated on a shared
    `CountDownLatch` so both call `findAndAllocateSpot(COMPACT)` at effectively the same instant.
    After `join()`-ing both, it prints which vehicle got the spot and which got "no spot
    available", and asserts `exactly one thread got the spot -> true` — the direct, observable
    proof that the synchronized `Deque` pool prevents double-allocation of the last spot.

## Edge cases covered

- Requesting a spot of a type the lot has none of (or already all occupied) returns
  `Optional.empty()` rather than throwing or returning an invalid spot.
- Two simultaneous requests for the very last spot of a type: exactly one succeeds, verified by
  running real concurrent threads rather than asserting it by inspection.
- Fee rounding: any partial hour (e.g. 90 minutes) bills a full additional hour, with a
  guaranteed minimum of 1 billable hour even for very short stays.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.parkinglot.ParkingLotDemo
```
