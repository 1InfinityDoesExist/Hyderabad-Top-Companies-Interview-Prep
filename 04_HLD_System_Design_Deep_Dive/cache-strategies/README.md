# cache-strategies

The three canonical caching write/read strategies — **cache-aside**, **write-through**,
**write-behind** — implemented against one simulated slow store, plus the **cache stampede**
(thundering herd) problem and its per-key coalescing fix. Every claim in the HLD chapter is
turned into a printed number.

## Key classes

### `BackingStore`
The stand-in for a database. Every `read`/`write` sleeps `latencyMillis` (120 ms in the main
demo, 60 ms in the stampede demo) and bumps an `AtomicInteger` counter. Those counters are
what make the strategies comparable: the interesting question is never "did it work" but
"how many times did we touch the database".

### `CacheAside`
Lazy loading. `get` checks the `ConcurrentHashMap` first; on a miss it reads through to the
store and populates. `put` writes to the store and then **invalidates** (`cache.remove`)
rather than updating the cache — deleting is safe under concurrency, whereas writing the new
value into the cache races with a concurrent loader that may have read the *old* row and be
about to overwrite you. The check-then-act shape of `get` is exactly what makes it
stampede-prone.

### `WriteThroughCache`
`put` writes the store first, then the cache, so the two are never out of step and the write
is durable the moment the call returns. The caller pays the full store latency on every
write. Reads afterwards are free.

### `WriteBehindCache`
`put` writes only the cache and enqueues the key on a `LinkedBlockingQueue`; a single daemon
flusher thread drains the queue and applies each write to the store. `close()` flips the
`accepting` flag and lets the drain loop finish the backlog before the executor terminates,
so no queued write is lost on a clean shutdown. It implements `AutoCloseable` so the demo can
use try-with-resources.

### `CoalescingCacheAside`
Same cache-aside contract, but the miss path is `cache.computeIfAbsent(key, this::loadOnce)`.
`ConcurrentHashMap` holds the bin lock for the duration of the mapping function, so **the
loader runs at most once per key** no matter how many threads arrive together — the other
threads block on that single in-flight load and then receive its result. This is
"single-flight" / request coalescing, the standard stampede fix, with no lock map to leak.

## Observed demo output (numbers from a real run)

1. **Cache-aside** — first read 120 ms (miss, 1 store read), next three reads `[0, 0, 0]` ms
   with the store read count still 1. Hit ratio 75%. A `put` costs 120 ms and invalidates, so
   the next read pays the 120 ms miss again and returns the *new* value.
2. **Write-through** — `put` takes 120 ms; the value is in both cache and store immediately;
   the subsequent read costs 0 ms and issues **zero** store reads.
3. **Write-behind** — five `put`s return in **0 ms total**. Immediately after, the store has
   only 1 of 5 writes applied and 4 keys are still queued. Sampling every 200 ms shows the
   store catching up: 2 → 4 → 5 writes, queue 3 → 1 → 0. After `close()`, all 5 rows are
   durable.
4. **Stampede** — 16 threads released by a `CountDownLatch` all miss the same hot key.
   Without coalescing the store is hit **16 times**; with coalescing it is hit **exactly
   once** (loader invocations = 1, fast-path hits = 0 because all 16 threads arrived before
   the value existed).

## Edge cases covered

- `computeIfAbsent` returning `null` (key genuinely absent from the store) stores no mapping,
  so a missing row is not cached as a phantom hit — `get` returns `Optional.empty()` and the
  next call retries the store. This deliberately does *not* implement negative caching.
- Write-behind shutdown drains the backlog rather than dropping it; the demo prints the store
  row count after `close()` to prove nothing was lost.
- Interruption inside `BackingStore.simulateNetworkAndDisk` re-sets the interrupt flag before
  throwing, and the flusher loop re-interrupts and exits — no swallowed interrupts.
- The demo's timing helper takes a single measurement per call site; the "hit" timings are
  measured on a separate list of calls so the reported miss latency is genuinely the miss.

## Trade-off summary the demo makes visible

| Strategy | Write latency | Read latency (warm) | Durability window | Failure mode |
|---|---|---|---|---|
| Cache-aside | store latency | 0 | immediate | first-read penalty, stampede |
| Write-through | store latency | 0 | immediate | every write pays full cost |
| Write-behind | ~0 | 0 | until flush | crash loses the queued tail |

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.cachestrategies.CacheStrategiesDemo
```

Total runtime is roughly 3 seconds — most of it is the deliberate simulated store latency.
