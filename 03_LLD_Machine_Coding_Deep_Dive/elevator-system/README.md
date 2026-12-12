# elevator-system

Companion code for Chapter 6, "Design an elevator system". Two separate problems live inside
this one question and conflating them is the usual failure: **which car answers a hall call**
(dispatch) and **what a car does next** (its state machine). Keeping them in different classes
is the whole design.

## Key classes

### `Direction`
`UP`, `DOWN`, `IDLE`. `IDLE` is a real state, not a null — a car with no work has no direction,
and modelling that explicitly removes a pile of null checks from `step()`.

### `ElevatorRequest`
An immutable hall call: the floor, plus the direction the *passenger* wants to travel. Carrying
the passenger's intended direction (not just the floor) is what lets a smarter dispatcher avoid
sending a down-bound car to somebody who wants to go up.

### `Elevator`
One car, and the state machine that moves it. The design decision worth defending:

```java
private final PriorityBlockingQueue<Integer> upStops = new PriorityBlockingQueue<>();
private final PriorityBlockingQueue<Integer> downStops =
    new PriorityBlockingQueue<>(11, Collections.reverseOrder());
```

**Two queues, ordered in opposite directions.** A single FIFO queue would make the car serve
stops in the order they were requested — floor 9, then floor 1, then floor 8 — which is how you
get a lift that yo-yos past its own passengers. Splitting the pending stops into "above me"
(min-heap, nearest floor first) and "below me" (max-heap via `Collections.reverseOrder()`,
highest floor first) means each `poll()` naturally returns the next stop **in the direction of
travel**. That is the SCAN / elevator algorithm, and it falls out of the data structure instead
of needing sort logic.

`addStop` routes a floor into the right queue by comparing against the current floor, and starts
a car moving only if it was `IDLE` — a car already travelling keeps its committed direction.

`step` is the state machine. If the queue for the current direction still has stops, the car
moves to the next one. If it is empty, the car **reverses** if the other queue has work, and
otherwise goes `IDLE`. Note that reversal consumes a tick without moving — that is correct
behaviour, a real elevator does not change direction and travel in the same instant.

`addStop`, `step` and `pendingStops` are `synchronized` because they read *and* write
`currentFloor`/`direction` together; the queues are already thread-safe individually, but "check
direction, pick a queue, poll, assign floor" is a compound operation. `currentFloor` and
`direction` are `volatile` so a dispatcher thread reading them for a distance calculation never
sees a stale cached value.

### `DispatchStrategy` / `NearestCarDispatchStrategy`
Dispatch policy behind a one-method interface. Nearest-car is the naive-but-reasonable default:
pick the car with the smallest `|currentFloor - requestFloor|`. Real buildings use look-ahead
cost functions (is the car already going that way? how many stops does it have?) and swapping in
`class ThroughputDispatchStrategy` requires zero changes to `Elevator` or `ElevatorController`.
This is the seam the interviewer is probing when they say "now optimise for wait time".

### `ElevatorController`
Thin coordinator: ask the strategy which car, tell that car to add a stop. It does not know how
a car moves, and a car does not know other cars exist.

## Patterns used

- **Strategy** — `DispatchStrategy` for car selection.
- **State machine** — `Elevator.step()` with `UP` / `DOWN` / `IDLE` transitions.
- **Priority queues as the ordering mechanism** — direction-ordered heaps rather than explicit
  sorting.
- **Separation of policy and mechanism** — controller decides *who*, elevator decides *how*.

## Edge cases demonstrated

1. **Nearest car wins** — the call at floor 5 goes to car 2 (at floor 8, distance 3) rather than
   car 1 (at floor 0, distance 5).
2. **Direction-ordered service** — car 1, holding stops for floors 1 and 2, serves 1 first even
   though the floor-2 call arrived first.
3. **A committed car keeps its direction** — car 2 is heading `DOWN` to floor 5 when the floor-9
   call arrives; it does not flip immediately, it queues 9 in `upStops`.
4. **Reversal costs a tick** — at tick 2, car 2 finishes its down-stops and flips to `UP` while
   staying at floor 5; it reaches floor 9 at tick 3.
5. **Idling** — with both queues drained, a car settles into `IDLE` rather than drifting.
6. **A late call wakes an idle car** — the floor-0 call at the end re-activates car 1 and it
   descends.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.elevator.ElevatorSystemDemo
```

`ElevatorSystemDemo` builds two cars (floor 0 and floor 8), dispatches four hall calls, then
steps the simulation tick by tick, printing every car's floor, direction and queued-stop count
after each tick so the state machine is visible.
