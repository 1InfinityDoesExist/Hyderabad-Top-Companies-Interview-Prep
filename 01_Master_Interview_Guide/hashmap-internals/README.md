# hashmap-internals

A real (not toy) reimplementation of the core mechanism inside `java.util.HashMap`, so the
"how does a hash map actually work" interview answer can be pointed at running code instead
of a diagram.

## Key classes

- `SimpleHashMap<K, V>` — the map itself. Internally it is:
  - `Object[] buckets` — an array of bucket heads, each either `null` or the first node of a
    singly linked chain (this mirrors real `HashMap`'s `Node<K,V>[] table`, just declared as the
    raw `Object[]` the task calls for, with a cast on read).
  - **Hash spreading**: `spread(hash) = hash ^ (hash >>> 16)` — folds the high bits of a key's
    `hashCode()` into the low bits before bucketing. This matters because bucket selection only
    looks at the low bits of the hash (see next point); without spreading, keys whose hash codes
    differ only in high bits would all collide.
  - **Bucket selection**: `index = spreadHash & (capacity - 1)`. This only works as a substitute
    for `% capacity` because `capacity` is always a power of two, so `capacity - 1` is a
    contiguous run of 1-bits.
  - **Collision handling**: each bucket is a linked list of `Node`s. `findNode` walks the chain
    comparing `hash` first (a cheap `int` comparison) and only falls back to `equals()` when the
    hashes match, exactly like the real implementation's short-circuit.
  - **Resize-and-rehash**: once `size > capacity * 0.75`, `resize()` doubles the capacity and
    walks every existing bucket, recomputing each node's new index from its *already-spread*
    stored hash and relinking it into the new bucket array. No entry is lost or recomputed via
    `hashCode()` again — only the mask changes.
- `HashMapInternalsDemo` — `main()` demo:
  - `demonstrateResize()` inserts 13 integer keys into a fresh map (default capacity 16,
    threshold 12) and prints capacity before and after — the 13th `put` pushes `size` past the
    threshold and capacity jumps from 16 to 32. All prior entries are proven still retrievable
    after the rehash.
  - `demonstrateCollisionHandling()` uses a private `CollidingKey` type whose `hashCode()` is a
    fixed constructor argument (both instances use `42`) but whose `equals()`/identity differ —
    a deliberately engineered collision. Both keys land in the same bucket and both `get()`
    calls still return the correct, distinct values, proving the chain walk is doing real
    key-vs-key comparison and not just returning whatever it finds first.

## Edge cases covered

- Hash collision between genuinely different keys, handled via chaining rather than data loss
  or overwrite.
- Growth trigger boundary (`size > capacity * 0.75`, not `>=`) and rehash correctness after
  growth.
- `get()` on a missing key returns `Optional.empty()` rather than `null`.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.hashmapinternals.HashMapInternalsDemo
```
