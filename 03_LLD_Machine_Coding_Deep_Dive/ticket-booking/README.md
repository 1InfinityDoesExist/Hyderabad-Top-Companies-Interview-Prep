# ticket-booking

Companion code for Chapter 8, "Design a movie ticket booking system". The seat map, the show
times and the pricing are all easy. The entire interview is really about one line: what stops
two people who click "Book" at the same millisecond from getting the same seat?

## Key classes

### `SeatHold`
An immutable record of "user X has a temporary claim on this seat until instant T". Both fields
are `final`; a hold is never mutated, it is replaced or removed. `isExpired()` compares against
`Instant.now()` at call time, which means expiry needs no timer thread, no scheduled sweeper and
no background job — a hold simply *becomes* invalid, lazily, the next time anybody looks at it.

### `SeatBookingService`
Two pieces of state and a deliberate two-phase protocol.

```java
private final Map<String, SeatHold> holds = new ConcurrentHashMap<>();
private final Set<String> confirmedSeats = ConcurrentHashMap.newKeySet();
```

**Why two phases at all?** Because payment takes time. Going straight from "seat is free" to
"seat is sold" would either hold a database lock across a payment gateway call (unacceptable) or
let two users both reach the payment page for one seat. A short-lived hold gives one user
exclusive right to pay, and returns the seat automatically if they wander off.

**`tryHold` — the atomic claim.**

```java
holds.computeIfPresent(seatId, (id, existing) -> existing.isExpired() ? null : existing);
SeatHold newHold = new SeatHold(userId, Instant.now().plus(holdDuration));
return holds.putIfAbsent(seatId, newHold) == null;
```

The first line is the lazy sweeper: `computeIfPresent` returning `null` *removes* the mapping,
so a lapsed hold is cleared exactly at the moment somebody tries to take the seat. It runs under
the map's per-bin lock, so two threads cannot both decide to clear the same entry and then both
insert.

The second is the claim itself. `putIfAbsent` is atomic and returns the *previous* value —
`null` means "the map was empty for this key and my hold went in", i.e. I won. The rejected
thread gets the winner's hold object back and returns `false`. This is the whole concurrency
answer, and the reason it must not be written as `if (!holds.containsKey(id)) holds.put(id, h)`:
that is a check-then-act with a window between the two calls, and both threads will happily walk
through it.

**`confirmBooking` — three guards, in order.**

```java
if (hold == null || hold.isExpired() || !hold.userId().equals(userId)) return false;
if (!confirmedSeats.add(seatId)) return false;
holds.remove(seatId);
```

1. **No hold** — nobody claimed it, or it was already confirmed and cleared.
2. **Expired** — the re-check at confirm time is essential. A hold that was valid when the
   payment started can lapse before the callback arrives; without this check the system would
   honour a stale claim and could double-sell a seat that has since been re-held by someone else.
3. **Wrong user** — you may only confirm your own hold.

Then `confirmedSeats.add(seatId)` is the final atomic gate: `Set.add` returns `false` if the
element was already present, so a duplicate confirm (a double-clicked button, a retried webhook)
is idempotent rather than destructive. Only after the seat is committed is the hold released.

`ConcurrentHashMap.newKeySet()` is used instead of a synchronized `HashSet` because it gives the
same lock-striped, CAS-backed `add` semantics as the map.

## Patterns used

- **Two-phase commit (hold, then confirm)** — the standard pattern for "reserve while the user
  pays".
- **Optimistic claim via atomic map primitives** — `putIfAbsent` / `Set.add` instead of
  `synchronized` blocks; no lock is held across a slow operation.
- **Lazy expiry** — time-based invalidation checked on read, no reaper thread.
- **Idempotent confirmation** — a repeated confirm returns `false` rather than corrupting state.

## Edge cases demonstrated

1. **Happy path** — hold then confirm succeeds, and the hold is cleared afterwards
   (`holder(A1)` becomes `Optional.empty`).
2. **Seat already held** — a second user's `tryHold` returns `false` while the first hold lives.
3. **Confirming somebody else's hold** — `confirmBooking(B2, chitra)` returns `false`; the real
   holder still succeeds afterwards.
4. **The race** — two threads released together by a `CountDownLatch` both call `tryHold` on seat
   C3; exactly one wins (`exactly one hold = true`), and only the winner can confirm.
5. **Confirm after expiry** — a 150 ms hold, a 220 ms sleep, and `confirmBooking` returns `false`
   even though the same user placed the hold. `isConfirmed` stays `false`, so the seat was not
   sold.
6. **Reclaiming a lapsed seat** — a different user can then hold and confirm the same seat, which
   proves the lazy sweep in `tryHold` actually cleared the dead entry.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.ticketbooking.TicketBookingDemo
```

`TicketBookingDemo` walks all six scenarios in order. The expiry scenario uses a deliberately
tiny 150 ms hold so the lapse is observable in a single run.
