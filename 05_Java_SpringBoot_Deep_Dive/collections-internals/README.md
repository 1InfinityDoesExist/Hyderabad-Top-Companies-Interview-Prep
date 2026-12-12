# collections-internals

Companion code for the "Collections Internals" chapter. It rebuilds enough of `HashMap` to make
the mechanism visible, then uses real JDK collections to show the two failures that actually reach
production: a lost-update race on `ConcurrentHashMap`, and a key class that breaks the
`equals`/`hashCode` contract.

## Key classes

### `SimpleHashMap<K, V>`
A stripped `HashMap`: array of buckets, chained `Node`s, resize at load factor 0.75.

- `spread(key)` — `h ^ (h >>> 16)`. The bucket index is `hash & (capacity - 1)`, which is a mask
  that only looks at the **low** bits. Without folding the high 16 bits down, two hash codes that
  differ only high up would land in the same bucket. That one xor is the entire defence.
- `indexFor(hash)` — `hash & (table.length - 1)`. Works only because capacity is a power of two,
  which is why the constructor rejects anything else. It is a cheap `AND` instead of a modulo.
- `put` — walks the chain comparing **cached hash first, then `equals`**. Hash comparison is an int
  compare and rejects almost every non-match without calling `equals` at all.
- `resize` — doubles the table and relinks every node. Because each `Node` stores its `hash`,
  `hashCode()` is never called again during a resize.
- Inspection helpers (`capacity`, `size`, `bucketOf`, `chainLengthAt`, `resizeThreshold`) exist so
  the demo can print internals rather than assert them.

The bucket walks are left as explicit `for` loops — this is a data-structure kernel, and node
chasing with a mutable `next` pointer is exactly the imperative form an interviewer expects.

### `ConcurrentCounters`
Two ways to increment a counter inside a `ConcurrentHashMap`:

```java
void incrementWrong(String key) {
  Integer current = counts.get(key);        // atomic
  counts.put(key, current == null ? 1 : current + 1);   // atomic
}                                            // ...but the PAIR is not

void incrementCorrect(String key) {
  counts.merge(key, 1, Integer::sum);        // whole update inside the bin lock
}
```

### `LruCache<K, V> extends LinkedHashMap<K, V>`
`super(capacity, 0.75f, true)` — the third argument switches the internal linked list from
insertion order to **access order**, so every `get` moves an entry to the tail. Overriding
`removeEldestEntry` to return `size() > capacity` makes the map evict its own head. Roughly 12
lines for a working LRU.

### `BadKey` / `GoodKey`
Identical classes except that `GoodKey` also overrides `hashCode()`. `BadKey` is the book's example
of overriding `equals` alone.

## Observed output

```
=== 2. Resize and rehash at load factor 0.75 ===
  start: capacity=4 threshold=3
  put #4 -> size=4 capacity=8    <- RESIZED, all keys rehashed
  put #7 -> size=7 capacity=16   <- RESIZED, all keys rehashed

=== 3. A deliberate collision: two keys, one bucket ===
  key 1  -> spread=1 bucket=1
  key 17 -> spread=17 bucket=1
  chain length at bucket 1 = 2
  get(1) = first     get(17) = seventeenth

=== 4. ConcurrentHashMap: get-then-put vs merge (8 threads x 20,000) ===
  expected         : 160,000
  incrementWrong   :  41,399   (lost 118,601 updates)
  incrementCorrect : 160,000

=== 5. equals() without hashCode(): the key that vanishes ===
  lookup.equals(stored)      = true
  broken.get(lookup)         = null   <- WRONG BUCKET, entry unreachable
  broken.containsKey(lookup) = false, yet map size = 1

=== 6. LruCache (access order) ===
  after put a,b,c -> [a, b, c]
  after get(a)    -> [b, c, a]
  after put d     -> [c, a, d]   (b evicted, not a)
```

## Edge cases demonstrated

- **Collision is not corruption.** Integer keys `1` and `17` both hash to bucket 1 at capacity 16
  (`17 & 15 == 1`). The chain grows to length 2 and both keys still return their own value.
  Collisions cost time, never correctness — the panic reaction of "my keys collided, data is lost"
  is wrong.
- **Resize is a relink.** The demo prints capacity crossing 4 → 8 → 16 at exactly the puts where
  `size` passes `capacity * 0.75`.
- **`ConcurrentHashMap` is not a magic mutex.** Each individual operation is atomic; the read-then-
  write *pair* is not. 8 threads lost ~74% of their increments. The exact number varies per run and
  per machine — what is deterministic is that `incrementWrong` is short and `incrementCorrect`
  hits 160,000 exactly, every time.
- **The unreachable entry.** `broken.containsKey(lookup)` is `false` while `broken.size()` is `1`.
  The entry was never lost; the map simply looks in the bucket derived from the identity hash of a
  different object. This is the classic cache-that-never-hits bug.
- **Access order vs insertion order.** `get(a)` before inserting `d` is what saves `a` and dooms
  `b`. With the default insertion-order `LinkedHashMap`, `a` would have been evicted instead.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.collectionsinternals.CollectionsInternalsDemo
```

The concurrency section spawns 8 platform threads and takes about a second; everything else is
instantaneous.
