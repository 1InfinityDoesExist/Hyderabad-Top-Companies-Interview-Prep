# rate-limiter-distributed

The HLD point that trips people up: **a per-instance rate limiter does not limit anything.**
This module runs the same policy (100 requests/minute for one tenant) two ways and prints the
global admitted count for each, then shows what a shared-store outage does to both `FAIL_OPEN`
and `FAIL_CLOSED` policies.

## Key classes

### `TokenBucket`
Capacity plus a refill period. `refill()` is *lazy and continuous*: on every access it adds
`capacity * elapsed / refillPeriod` tokens (as a `double`, so fractional accrual is not lost)
and clamps at capacity. No background thread, no scheduled task — a bucket that nobody touches
costs nothing. Both public methods are `synchronized`, so `tokens` and `lastRefillNanos` are
mutated atomically as a pair.

### `InProcessRateLimiter`
One `TokenBucket` per client id in a local `ConcurrentHashMap`. Correct in isolation. This is
the implementation almost everyone writes first, and the one the demo breaks.

### `SharedCounterStore`
The Redis stand-in. `checkAndDecrement(clientId)` is the whole idea: a
**compare-and-set loop** on an `AtomicLong` — read the remaining count, bail out if it is
`<= 0`, otherwise CAS it down by one and retry the loop if another caller won the race. That
CAS is what a real deployment gets from Redis' single-threaded `DECR` or a Lua script; a
`get()` followed by a `set()` here would leak admissions under load. It also counts
`roundTrips` (the price of the design) and can be flipped to unavailable to simulate an
outage, in which case it throws `SharedStoreUnavailableException`.

### `DistributedRateLimiter` + `FailureMode`
Delegates to the shared store and catches `SharedStoreUnavailableException`. The enum decides
the answer when the store is unreachable: `FAIL_OPEN` admits, `FAIL_CLOSED` rejects. Store
failures are counted separately from rejections so the two are never confused in the output.

### `AppInstance`
A simulated service replica: a name, a `RateLimiter`, and atomic admitted/rejected counters.
Three of these behind a round-robin "load balancer" is the entire fleet model.

## What the demo prints (observed run)

**1. In-process limiter, 450 requests round-robin across 3 instances**
```
app-1  admitted= 100 rejected=  50
app-2  admitted= 100 rejected=  50
app-3  admitted= 100 rejected=  50
nominal global limit = 100, actually admitted = 300 -> 3.0x over-admission
```
Every instance obeyed the policy. The fleet violated it by exactly the replica count. Scale to
20 pods and the tenant gets 2,000/minute against a 100/minute contract.

**2. Shared counter store, same traffic**
```
app-1  admitted=  34 | app-2  admitted=  33 | app-3  admitted=  33
nominal global limit = 100, actually admitted = 100 -> capped correctly
store round-trips = 450, tokens left = 0
```
Correct, at the cost of one network hop per request — the trade-off to state out loud in an
interview.

**3. Same store, three threads racing**
```
app-1  admitted=  35 | app-2  admitted=  30 | app-3  admitted=  35
admitted under race = 100 (must still be exactly 100)
```
The per-instance split shifts run to run; the total does not. That is the CAS loop working.

**4. Store outage**
```
FAIL_OPEN    healthy admitted=20, then store down: admitted=50 rejected=0  (store errors=50)
FAIL_CLOSED  healthy admitted=20, then store down: admitted=0  rejected=50 (store errors=50)
```
`FAIL_OPEN` trades the limit for availability; `FAIL_CLOSED` trades availability for
protection. Public read APIs usually pick open; anything that costs money picks closed.

**5. Refill**
```
drained 5 tokens, next attempt allowed = false, available = 0
after 300 ms: available = 3, allowed = true
after a further 600 ms: available = 5 (capped at capacity 5)
```
Proves the lazy refill accrues proportionally (300 ms of a 500 ms / 5-token window ≈ 3 tokens)
and never exceeds capacity.

## Edge cases covered

- **Burst accrual is capped** at capacity, so an idle client cannot bank an unlimited burst.
- **Fractional tokens** are preserved as a `double`, so a client polling every 10 ms is not
  starved by repeated truncation to zero.
- **Store failure is not a rejection.** `storeFailures` is counted separately, which is what
  lets you alert on "the limiter is degraded" rather than on "traffic is being throttled".
- **Unknown client** returns the full limit from `remainingFor` instead of throwing.
- The concurrent scenario deliberately uses a `CountDownLatch` start gate so all three threads
  contend at once — without it, the threads would mostly run in sequence and the race would
  not be exercised.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.ratelimiterdistributed.RateLimiterDistributedDemo
```
