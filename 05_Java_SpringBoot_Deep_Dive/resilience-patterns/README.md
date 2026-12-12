# resilience-patterns

Companion code for the "Resilience" chapter. A hand-rolled circuit breaker and an exponential-
backoff-with-jitter retry — **no Resilience4j, no Hystrix, no Spring Retry**. Roughly 60 lines of
Java each, which is the point: you can be asked to write these on a whiteboard.

## `CircuitBreaker`

The book's three-state machine.

```
CLOSED  --failureThreshold consecutive failures-->  OPEN
OPEN    --openDurationMillis elapsed-->             HALF_OPEN
HALF_OPEN --probe succeeds-->                       CLOSED
HALF_OPEN --probe fails-->                          OPEN
```

- `consecutiveFailures` is an `AtomicInteger`; `state` and `openedAt` are `volatile` so other
  threads see a trip immediately.
- **Any success resets the failure count to zero.** The threshold counts *consecutive* failures, so
  a service failing 40% of the time will not trip a threshold-3 breaker — that is intentional, and
  it is why production breakers usually use a failure *rate* over a rolling window instead.
- In `OPEN`, the fallback is returned **without calling the action at all**. That is the whole
  mechanism: not "fail faster", but "do not touch the sick dependency".
- In `HALF_OPEN`, exactly one call is let through. On failure the breaker re-opens immediately
  (`|| state == HALF_OPEN` in the catch block), without waiting to accumulate `failureThreshold`
  failures again.
- The breaker never rethrows. Callers always get a value, so `call` is safe to use where a
  degraded response beats an error.

A `transitionListener` hook plus a recorded `transitions()` list exist purely so the demo can print
the state machine walking itself.

## `RetryPolicy.retryWithBackoff`

The book's method, kept faithfully:

```java
long backoff = baseDelayMillis * (1L << attempt);            // 100, 200, 400, ...
long jitter  = ThreadLocalRandom.current().nextLong(backoff / 2 + 1);
Thread.sleep(backoff / 2 + jitter);                          // uniform in [backoff/2, backoff]
```

`1L << attempt` is the doubling. The jitter spreads the delay uniformly across the top half of the
window, so N clients that all failed at the same instant do not all retry at the same instant —
without it, a recovering service gets hit by a synchronised wave and falls over again. An overload
takes a `LongConsumer` so the demo can record the delays actually slept.

## Observed output

```
=== 1. Circuit breaker: CLOSED -> OPEN -> HALF_OPEN -> CLOSED ===
    call 1   state=CLOSED    -> FALLBACK:queued-for-retry took 121646 us (121.6 ms)
    call 2   state=CLOSED    -> FALLBACK:queued-for-retry took 120318 us (120.3 ms)
    TRANSITION CLOSED -> OPEN (failure 3: payment-gateway 503)
    call 3   state=CLOSED    -> FALLBACK:queued-for-retry took 132277 us (132.3 ms)
    call 4   state=OPEN      -> FALLBACK:queued-for-retry took      5 us (0.0 ms)
    call 5   state=OPEN      -> FALLBACK:queued-for-retry took      1 us (0.0 ms)
  downstream actually contacted 3 times for 5 calls
    TRANSITION OPEN -> HALF_OPEN (open window elapsed, letting one probe through)
    TRANSITION HALF_OPEN -> OPEN (failure 4: payment-gateway 503)
    TRANSITION OPEN -> HALF_OPEN (open window elapsed, letting one probe through)
    TRANSITION HALF_OPEN -> CLOSED (probe succeeded, circuit closed)
  final state=CLOSED consecutiveFailures=0
```

**121,646 us versus 5 us.** A CLOSED-state call pays the full 120 ms downstream latency even though
it is going to fail; an OPEN-state call returns in about five *microseconds* — four orders of
magnitude faster — because no network call happens.

```
=== 2. Exponential backoff with jitter: the actual delays used ===
  run    delays actually slept (ms)         result
  1      [82, 121, 353]                     CHARGED:ORD-R1
  2      [66, 147, 342]                     CHARGED:ORD-R2
  3      [90, 178, 331]                     CHARGED:ORD-R3
  4      [70, 105, 370]                     CHARGED:ORD-R4
```

Four runs of the identical policy against the identical failure pattern, and no two delay sequences
match. Each column stays inside its window — `[50,100]`, `[100,200]`, `[200,400]` — while doubling.
That spread *is* the jitter.

```
=== 4. What the breaker is worth: downstream calls avoided ===
                     downstream     elapsed ms
  no breaker                 20           2404
  with breaker                3            361
  calls shed: 17 of 20, time saved: 2043 ms
```

## Edge cases demonstrated

- **HALF_OPEN failing re-opens immediately** — transition 3 in the log. The breaker does not need
  three more failures to give up on a still-broken dependency.
- **Recovery is automatic.** Nothing resets the breaker manually; the open window expires, a probe
  goes through, it succeeds, and the circuit closes.
- **Retry exhaustion rethrows the last exception** rather than returning a fallback — retry and
  fallback are different concerns, and section 3 shows the `IllegalStateException` escaping after
  3 attempts and 496 ms.
- **A genuine flaw in the book's retry, called out rather than hidden**: the loop sleeps *after*
  the final attempt too. Section 3 prints three delays for three attempts — the last one buys
  nothing and just adds ~200 ms to the failure path. A production policy sleeps only between
  attempts.
- **The demo reports pre-call state**, so `probe 2 state=OPEN -> CHARGED:ORD-7` reads correctly: it
  entered OPEN, transitioned to HALF_OPEN inside the call, and succeeded.

## What this does not demonstrate

Everything here is single-threaded. The breaker's fields are `volatile` and its counter is atomic,
but under real concurrency several threads can slip into `HALF_OPEN` together before one of them
flips the state — a real implementation gates the probe with a CAS. Similarly, a fixed
`failureThreshold` on *consecutive* failures is the simplest useful policy, not the best one;
production breakers use a sliding-window failure rate with a minimum-calls floor. Both are noted
here rather than papered over.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.resilience.ResiliencePatternsDemo
```

Takes about 6 seconds, almost all of it simulated downstream latency and backoff sleeps. Delay
values and microsecond timings differ every run — the shapes do not.
