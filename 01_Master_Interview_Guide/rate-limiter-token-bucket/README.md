# rate-limiter-token-bucket

A lock-free, per-client token-bucket rate limiter enforced by a `jakarta.servlet.Filter` in
front of `GET /api/ping`.

## Layers

- `domain.TokenBucket` — the algorithm itself. Bucket capacity 10, refill rate 5 tokens/second,
  refilled **lazily on check** (no `@Scheduled` background task): every `tryConsume()` call
  computes elapsed time since the bucket's last update and tops up tokens proportionally
  (`min(capacity, tokens + elapsedSeconds * refillRate)`) before deciding whether a token is
  available.
  - **Why a CAS loop over `AtomicReference<BucketState>` instead of two separate
    `AtomicInteger`/`AtomicLong` fields**: refilling and consuming both need to read the *token
    count* and the *last-refill timestamp* together and write them back together. Splitting them
    into two independent atomics would reintroduce exactly the check-then-act race the exercise
    warns against — thread A could read the old timestamp, thread B could refill and consume
    based on a newer timestamp, and thread A could then overwrite B's update with stale data.
    Bundling both fields into one immutable `BucketState` record and updating it via a single
    `compareAndSet` loop makes read-refill-consume one atomic, lock-free operation: if another
    thread updated the state first, the CAS fails, `tryConsume()` retries with the fresh state,
    and no thread can ever observe or apply a stale combination of tokens and timestamp.
  - This is what makes the limiter correct under concurrency: two simultaneous requests for the
    same client racing for the last available token will cause exactly one CAS to succeed and
    the other to retry and see zero tokens left, never both succeeding.
- `service.RateLimiterService` — a `ConcurrentHashMap<String, TokenBucket>` keyed by client id,
  lazily creating a fresh bucket per new key via `computeIfAbsent`.
- `filter.RateLimitingFilter` — a plain `Filter` (not a `@Component`, so Spring Boot does not
  auto-register it globally). Reads `X-Client-Id` (falls back to `"anonymous"` if absent), calls
  `RateLimiterService.tryConsume(clientId)`, and either continues the chain (token available) or
  writes a `429 Too Many Requests` with a `Retry-After: 1` header and a JSON
  `RateLimitErrorResponse` body.
- `config.RateLimiterFilterConfig` — registers `RateLimitingFilter` via `FilterRegistrationBean`
  scoped only to `/api/ping`, so the rate limit doesn't accidentally apply to actuator or other
  future endpoints.
- `controller.PingController` — `GET /api/ping` returns a trivial `PingResponse` when a token
  was available; the filter runs in front of it so the controller method itself never needs to
  know about rate limiting.
- `dto` — `PingResponse`, `RateLimitErrorResponse`.

## Edge cases covered

- Concurrent requests for the same client racing for the last token: exactly one wins (proven
  by the CAS-loop design, not just asserted).
- Missing `X-Client-Id` header falls back to a shared `"anonymous"` bucket rather than erroring.
- Different client ids get fully independent buckets — one client being rate-limited never
  affects another.
- Token refill is proportional to elapsed wall-clock time, so a client that waits long enough
  always recovers capacity without needing a restart or manual reset.

## Run

```bash
mvn spring-boot:run
./curl.sh
```

`curl.sh` fires 15 rapid requests from the default client: the first 10 or so should return
`200`, the rest `429`, demonstrating the bucket capacity being exhausted. It then shows a
different `X-Client-Id` succeeding independently, and prints the JSON body of a `429` response.
