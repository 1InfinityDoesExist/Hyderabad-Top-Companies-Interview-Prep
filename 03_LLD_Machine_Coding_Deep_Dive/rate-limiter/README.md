# rate-limiter

Companion code for Chapter 5, "Design a rate limiter". Almost everybody gets the algorithm
right and the concurrency wrong. The interesting part of this problem is not "what is a token
bucket", it is "what happens when 20 threads check the same counter at the same instant".

## Key classes

### `RateLimiter`
One method: `boolean tryAcquire(String clientKey)`. It returns a boolean rather than throwing,
because being rate-limited is a normal outcome that the caller turns into an HTTP 429 — not an
exceptional condition. The `clientKey` parameter is what makes the limiter per-tenant: an API
key, a user id, an IP. Keeping it a parameter (instead of one limiter instance per client) means
the caller does no bookkeeping.

### `TokenBucketRateLimiter`
A `ConcurrentHashMap<String, Bucket>` of independent buckets, created lazily with
`computeIfAbsent`. That call is atomic: two threads arriving for a brand-new client key cannot
create two buckets and each get a full allowance — the map guarantees the mapping function runs
at most once per absent key.

Token bucket, not fixed window, because a bucket allows a *burst* up to capacity and then forces
the caller to slow to the refill rate. That is what real APIs want: a client that has been quiet
should be allowed a short spike.

### `Bucket` (private static nested)
Nested and private because a bucket has no meaning outside its limiter, and `static` so it does
not hold a hidden reference to the enclosing limiter. Two fields, two very different concurrency
tools, and the choice of each is the point of the chapter:

```java
boolean tryConsume(int capacity, long refillIntervalMillis) {
  refillIfDue(capacity, refillIntervalMillis);
  return tokens.getAndUpdate(t -> t > 0 ? t - 1 : t) > 0;
}
```

- **`tokens.getAndUpdate(...)`** is a compare-and-swap loop, and it is the whole ballgame. The
  naive version — `if (tokens.get() > 0) tokens.decrementAndGet();` — is a check-then-act race:
  five threads can all read `1` and all decrement, and you have handed out five permits from a
  one-token bucket (and left the counter at `-4`). `getAndUpdate` re-reads and retries until the
  swap lands, so the decrement and the "was it positive?" test are one atomic step. The clamp
  `t > 0 ? t - 1 : t` also stops the counter from going negative under a rejected burst.
  `getAndUpdate` returns the value *before* the update, so `> 0` is exactly "there was a token
  for me".
- **`volatile long lastRefillTime`** plus a `synchronized refillIfDue`. Refill is a
  read-modify-write across *two* fields (`tokens` and `lastRefillTime`), which a single CAS
  cannot cover, so it takes the monitor. It is also cheap: the lock is held for a comparison in
  the overwhelming majority of calls. `volatile` on the field means a thread that skips the
  refill still sees a fresh value rather than a cached one.

This is the deliberate mix the chapter is teaching: lock-free where a single variable suffices,
a lock where an invariant spans several.

## Patterns used

- **Strategy behind an interface** — swapping in a sliding-window or leaky-bucket implementation
  touches no caller.
- **Lazy per-key state** — `computeIfAbsent` for atomic bucket creation.
- **CAS over locking on the hot path** — `AtomicInteger.getAndUpdate`.
- **Nested private state object** — `Bucket` is an implementation detail, not API.

## Edge cases demonstrated

1. **Burst then reject** — five requests at a 3-token bucket: three `ALLOWED`, two
   `REJECTED (429)`.
2. **Independent buckets per client** — `api-key-beta` gets its full three permits *after*
   `api-key-alpha` is completely drained; `buckets tracked: 2`.
3. **Refill** — a 2-token / 300 ms bucket is drained, the demo sleeps 350 ms, and the allowance
   comes back (`ALLOWED, ALLOWED, REJECTED` again).
4. **No oversell under contention** — 20 threads released simultaneously against a 5-token
   bucket produce exactly `allowed = 5, rejected = 15`. This is the assertion that fails if you
   replace `getAndUpdate` with check-then-decrement.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.ratelimiter.RateLimiterDemo
```

`RateLimiterDemo` runs all four scenarios in order and prints the verdict for every request,
the remaining token count per client, and the allowed/rejected tally from the threaded burst.
