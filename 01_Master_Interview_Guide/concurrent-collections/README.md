# concurrent-collections

Runs the exact same increment-heavy workload against three different map strategies so the
correctness/performance trade-offs are visible in the output rather than asserted.

## Workload

`THREAD_COUNT = 8` threads, submitted via an `ExecutorService`, each perform
`INCREMENTS_PER_THREAD = 200,000` increments cycling through a fixed set of 5 keys
(`alpha, beta, gamma, delta, epsilon`). The expected grand total across all keys is
`8 * 200,000 = 1,600,000`. Every scenario runs the identical increment count, only the map and
the synchronization strategy change.

## The three strategies

- **`demonstrateHashMapRace()`** — a plain `HashMap<String, Integer>`, incremented with a
  classic check-then-act: `get(key)` then `put(key, value + 1)`, no external synchronization.
  Two threads can both read the same current value before either writes back, so one thread's
  increment is silently lost. Because all 5 keys already exist before the concurrent phase
  starts, the map never needs to resize mid-flight — the only race is on the value field of an
  existing entry, so this reliably prints a **wrong total below 1,600,000** without ever
  crashing or hanging.
- **`demonstrateSynchronizedMap()`** — `Collections.synchronizedMap(new HashMap<>())`, with the
  check-then-act block wrapped in `synchronized (counts)`. `synchronizedMap`'s own mutex is the
  map instance itself, so synchronizing on `counts` reuses that same lock and makes the compound
  get-then-put atomic. This is always correct (total is exactly 1,600,000) but every single
  increment, regardless of key, funnels through **one global lock**, so throughput suffers under
  8-way contention.
- **`demonstrateConcurrentHashMap()`** — `ConcurrentHashMap<String, Integer>` using
  `merge(key, 1, Integer::sum)`, which performs the read-modify-write atomically per bucket
  without a single map-wide lock. This is both correct (total is exactly 1,600,000) and
  measurably faster than the synchronized map because different keys can be updated by
  different threads concurrently instead of queuing behind one lock.

## Key class

- `ConcurrentCollectionsDemo` — `runWorkload(Runnable)` wires up the executor, submits
  `THREAD_COUNT` identical tasks, times only the `invokeAll` phase, and returns elapsed
  nanoseconds. `report(...)` prints expected vs. actual total, elapsed milliseconds, and the
  full per-key count map for each strategy.

## Edge cases / gotchas demonstrated

- Check-then-act on a plain `HashMap` is unsafe even when no key is ever newly inserted
  concurrently (no resize risk) — the value-field race alone is enough to lose updates.
- `Collections.synchronizedMap` only makes *individual* calls thread-safe; compound operations
  still require the caller to synchronize externally on the same mutex (the map itself).
- `ConcurrentHashMap.merge` gives per-key atomicity without a caller-side lock at all.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.concurrentcollections.ConcurrentCollectionsDemo
```
