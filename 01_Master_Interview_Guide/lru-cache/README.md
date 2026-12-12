# lru-cache

An O(1)-get, O(1)-put LRU cache built the standard interview way: a hash index for O(1) lookup
plus a doubly linked list for O(1) reordering, with sentinel `head`/`tail` nodes so there is
never a null check at either boundary.

## Key classes

- `LruCache` — `index` is a `HashMap<Integer, Node>` mapping each key directly to its list node
  (no linear search ever needed). The list is ordered most-recently-used (right after `head`) to
  least-recently-used (right before `tail`):
  - `head` and `tail` are permanent **sentinel** nodes that are never removed and never hold real
    data. Every real node's `prev`/`next` always points to *some* node — either another real node
    or a sentinel — which is exactly why `addToFront`, `removeNode`, and `moveToFront` need zero
    `if (node == prev/next == null)` special casing: `head.next` and `tail.prev` are always valid
    references, even when the cache is empty (they point at each other).
  - `get(key)`: a `HashMap` lookup finds the node in O(1); if found, `moveToFront` unlinks it from
    its current position and relinks it immediately after `head` — O(1), no list traversal.
  - `put(key, value)`: if the key exists, update its value in place and promote it, same as
    `get`. Otherwise, if `index.size() >= capacity`, evict `tail.prev` (the true
    least-recently-used node, adjacent to the tail sentinel) before inserting the new node at the
    front.
  - `evictLeastRecentlyUsed()` unlinks `tail.prev` from the list **and** removes it from the
    `HashMap` by key — both structures must stay in sync or `get()` would return a stale node
    that no longer belongs to the list.
- `LruCacheDemo` — `main()`:
  - `demonstrateCapacityEviction()`: capacity 3, insert keys `1, 2, 3`, then insert a 4th key.
    Key `1` (the oldest, untouched key) is evicted; `get(1)` returns empty while `2`, `3`, `4`
    are all still present.
  - `demonstrateGetPromotesToMostRecentlyUsed()`: same setup, but this time `get(1)` is called
    *before* the 4th insert, promoting key `1` to most-recently-used. The 4th insert now evicts
    key `2` instead — a **different** key than the first scenario evicted, which is the direct,
    observable proof that `get()` changes eviction order rather than being a read-only operation.

## Edge cases covered

- Sentinel-node design eliminates null-check special casing at the list boundaries entirely.
- Updating an existing key's value promotes it exactly like a fresh `get()` would, rather than
  leaving its position unchanged.
- `get()` on a missing key returns `Optional.empty()` instead of `null` or a sentinel value.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.lrucache.LruCacheDemo
```
