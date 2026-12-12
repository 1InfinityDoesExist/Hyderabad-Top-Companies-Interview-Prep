# generic-cache

Companion code for Chapter 4, "Design an LRU / generic cache". The interview trap here is
answering "LRU" and hard-coding a `LinkedHashMap` with `removeEldestEntry`. That works, and it
also welds the eviction rule into the cache. The moment the follow-up arrives — "now make it
LFU", "now add TTL" — you rewrite the class. This design puts the eviction rule behind an
interface instead.

## Key classes

### `EvictionPolicy<K>`
Four methods, and every one of them exists for a reason:

- `recordAccess(key)` — a read happened; policies that care about recency reorder here.
- `recordInsert(key)` — a write happened; the key becomes tracked.
- `evictionCandidate()` — "who should leave?", asked only when the cache is at capacity.
- `remove(key)` — the cache dropped a key; stop tracking it.

The policy never sees values, only keys. That is what makes it reusable across
`GenericCache<String, User>` and `GenericCache<Long, byte[]>` alike. An LFU policy is a new class
implementing the same four methods — `GenericCache` does not change at all.

### `LruPolicy<K>`
Recency order in a `LinkedHashSet`. Insertion order is the iteration order, so the *first*
element is always the least recently used and `evictionCandidate()` is
`order.iterator().next()` — O(1), no scan. The promotion trick is `recordAccess`: `remove` then
`add` moves the key to the tail of the iteration order. Removing first is essential —
`LinkedHashSet.add` on a key that is already present is a no-op and does **not** reorder, so
without the `remove` the promotion would silently do nothing.

Every method is `synchronized`. The set itself is not thread-safe, and a policy is shared state.

### `GenericCache<K, V>`
Holds the data in a `ConcurrentHashMap` and delegates every eviction decision to the policy.
`put` is the interesting method: it evicts **only** when the key is new *and* the store is at
capacity. Overwriting an existing key must not evict anybody — a common bug is checking
`size() >= capacity` alone and shrinking the cache on every update.

Both `get` and `put` are `synchronized`. This is deliberate and worth being able to defend in an
interview: the store is already thread-safe on its own, but "check size, pick a victim, remove
the victim, insert the new entry, tell the policy" is a *compound* operation. Two concurrent
`put`s could otherwise both read `size == capacity`, both evict, and leave the cache under-filled
with the policy's bookkeeping out of sync with the store. The concurrent map protects a single
operation; the monitor protects the invariant across operations.

## Patterns used

- **Strategy** — `EvictionPolicy` is the pluggable rule.
- **Generics** — `<K, V>` keeps the cache usable for any key/value pair; the policy is
  parameterized on `K` only.
- **Optional over null** — `get` returns `Optional<V>`, so "absent" and "present but null" are
  never confused.
- **Coarse-grained locking around a compound invariant** — concurrent collection *plus*
  `synchronized`, not one or the other.

## Edge cases demonstrated

1. **Straight eviction** — capacity 3, four inserts, no reads: `user:1` (the oldest) is dropped.
2. **A read changes the victim** — same four inserts, but `get("user:1")` between the third and
   fourth put promotes `user:1`, so `user:2` is evicted instead. The demo prints the policy's
   internal order before and after so the promotion is visible:
   `[user:1, user:2, user:3]` becomes `[user:2, user:3, user:1]`.
3. **Capacity is never exceeded** — `size=3` after every put past the limit.
4. **Miss returns `Optional.empty`** — reading an evicted key is a clean miss, not a null.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.genericcache.GenericCacheDemo
```

`GenericCacheDemo` runs the same insert workload twice against two caches, differing only in a
single `get`, and prints the resulting cache contents side by side to prove the promotion
changed which key was evicted.
