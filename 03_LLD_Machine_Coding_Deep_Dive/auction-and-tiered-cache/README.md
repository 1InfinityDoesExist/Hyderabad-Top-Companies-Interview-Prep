# auction-and-tiered-cache

Companion code for Chapter 10, which pairs two smaller machine-coding problems. They are in one
module because they teach the same lesson from opposite directions: **pick the data structure
that makes the rule true by construction**, rather than writing code that hunts for the answer.

## Part 1 — `UniqueBidAuction`

The rule is not "highest bid wins". It is "highest bid that **exactly one person** placed wins".
A tied top bid is disqualified entirely, and the winner may be several places down the list. The
naive approach — sort all bids, then scan back up looking for one that is not duplicated — works
but recomputes everything per query.

```java
private final Map<Integer, Integer> bidCountByAmount = new TreeMap<>(Collections.reverseOrder());
private final Map<Integer, String> firstBidderByAmount = new HashMap<>();
```

- **`TreeMap` with `Collections.reverseOrder()`** — amounts are kept sorted **descending**, so
  iterating the entry set walks from the highest bid downward with no sorting step at query time.
- **The value is a count, not a bidder** — this is the trick. Storing `amount -> bidder` would
  make a tie invisible (the second bidder overwrites the first). Storing `amount -> count` via
  `merge(amount, 1, Integer::sum)` makes uniqueness a `== 1` test.
- **`firstBidderByAmount` with `putIfAbsent`** — the identity of the winner is only ever needed
  for amounts whose count is 1, and for those there *is* exactly one bidder, so recording the
  first one is sufficient. `putIfAbsent` keeps it that way.

`winningBidder()` then walks the descending map and returns the first amount with a count of 1 —
early exit on the first unique bid, `Optional.empty()` if every amount is contested. Both methods
are `synchronized` because a bid mutates two maps and a query reads both; a reader must not see
the count incremented before the bidder is recorded.

## Part 2 — `CacheTier` / `TieredCache` / `InMemoryCacheTier`

A read-through cache hierarchy: L1 (fastest, smallest) in front of L2 in front of L3 (slowest,
largest — think local map, then Redis, then the database).

```java
for (int i = 0; i < tiers.size(); i++) {
  Optional<String> value = tiers.get(i).get(key);
  if (value.isPresent()) {
    for (int j = 0; j < i; j++) tiers.get(j).put(key, value.get());
    return value;
  }
}
```

The inner loop is the entire point and it is easy to leave out. Finding a value at L3 and just
returning it means the *next* request pays the L3 cost again — the cache never warms. Back-filling
every tier the request already missed (`j < i`, so exactly the tiers above the hit) is what makes
the second read fast. `TieredCache` knows nothing about how any tier stores data: it is
`List<CacheTier>`, so adding an L4 is a constructor argument.

The index-based loops here are deliberate — the promotion needs the *position* of the hit, which
is precisely the thing a for-each hides.

`InMemoryCacheTier` is a runnable `CacheTier` backed by a `ConcurrentHashMap`, plus hit/miss
counters so the demo can prove where each read was served from rather than just asserting it.

## Patterns used

- **Sorted map as the query plan** — descending `TreeMap` removes the sort from the read path.
- **Counting map** — `merge(k, 1, Integer::sum)` to make "is this unique?" O(1).
- **Chain of responsibility** — each cache tier gets a shot at the key in order.
- **Read-through with promotion** — a deep hit back-fills the shallow tiers.
- **Interface-based composition** — `List<CacheTier>` means tier count and tier technology are
  both configuration, not code.

## Edge cases demonstrated

**Auction**
1. **Highest overall bid loses** — 800 is bid by both `bilal` and `chitra`, so it is
   disqualified; `dev` wins with 700. The demo prints the full `amount -> count` map so the
   disqualification is visible.
2. **Non-adjacent winner** — 650 and 500 also exist; the scan stops at the first unique amount
   from the top, not the first amount from the top.
3. **No unique bid at all** — a two-bidder auction where both bid 100 returns `Optional.empty`.

**Tiered cache**
4. **L3 hit promotes** — after one `get`, L1 and L2 both hold the key (`misses=1` each,
   `L3 hits=1`).
5. **Second read is served by L1** — `L1 hits` goes to 1 while L2 and L3 counters are unchanged,
   proving the deeper tiers were never consulted.
6. **Full miss** — an unknown key increments a miss on all three tiers, returns
   `Optional.empty`, and writes nothing.
7. **Write-through `put`** — a write lands in every tier, so no tier can serve a stale value.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.auctiontieredcache.AuctionAndTieredCacheDemo
```

`AuctionAndTieredCacheDemo` runs the auction scenarios first, then the cache scenarios, printing
each tier's hit/miss counters and key set after every operation.
