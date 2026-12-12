# feed-fanout

Companion code for the "News Feed / Timeline" chapter. It runs the same social graph and the same
18 posts through **three** feed strategies and prints the cost of every write and every read, so
the trade-off stops being a hand-wave and becomes a number.

## The three strategies

| | on publish | on read | breaks when |
| --- | --- | --- | --- |
| **fan-out-on-write** | push the post into every follower's precomputed feed | one lookup | an author has millions of followers — one post becomes millions of writes |
| **fan-out-on-read** | one append to the author's own timeline | one lookup **per followee**, then merge | a user follows hundreds of accounts — every feed load is a scatter-gather |
| **hybrid** | write-fanout for normal authors, read-fanout for celebrities | one lookup, plus one per celebrity followed | nothing, at the cost of a merge step for celebrity followers |

## Key classes

- **`FeedService`** — the shared contract: `follow`, `publish`, `feedFor(userId, followees, limit)`,
  `metrics()`. Having all three implement it is what lets the demo run identical workloads through
  each and compare like for like.
- **`WriteFanoutFeedService`** — `Map<String, Deque<Post>> precomputedFeed`. `publish` walks the
  author's follower list and `addFirst`s the post into each follower's deque. Reads are one map
  lookup.
- **`ReadFanoutFeedService`** — `Map<String, List<Post>> postsByAuthor`. `publish` is a single
  append. `feedFor` flat-maps over the followee list, merges, sorts by `createdAt` descending and
  truncates.
- **`HybridFeedService`** — the book's class. `CELEBRITY_FOLLOWER_THRESHOLD = 10_000`. `publish`
  always appends to the author timeline, then **returns early** without touching follower feeds if
  the author is above the threshold. `feedFor` concatenates the reader's precomputed feed with the
  posts of any celebrity followees, then sorts and limits. `isCelebrity` is the one predicate that
  drives both halves.
- **`FeedMetrics`** — `AtomicLong` counters for posts published, feed writes, and feed-store reads.
  Every strategy is instrumented identically; the demo takes before/after snapshots to attribute
  cost to a single post or a single feed request.
- **`SocialGraph`** — one celebrity with 12,000 followers plus five ordinary authors (120–400
  followers), and two readers: `reader-1` follows the celebrity, `reader-2` does not. That second
  reader is what proves the hybrid keeps ordinary reads at a single lookup.
- **`SlidingWindowCounter`** — the book's per-minute bucket counter (`Deque<long[]>` of
  `{bucketKey, count}`), with `evictOlderThan` dropping buckets that fall out of the window on
  every touch. All three public methods are `synchronized`; memory is O(minutes in window), not
  O(events).

## Observed numbers

```
=== 2. Write amplification: feed writes per published post ===
  strategy              posts    feed writes      writes/post
  fan-out-on-write         18         39,660           2203.3
  fan-out-on-read          18             18              1.0
  hybrid                   18          3,678            204.3

=== 3. Cost of ONE post, per author ===
  author            followers fan-out-on-write  fan-out-on-read     hybrid
  cricket-star         12,000           12,000                1          1
  chef-anu                400              400                1        401

=== 4. Cost of ONE feed request, per reader ===
  reader     followees  fan-out-on-write  fan-out-on-read     hybrid
  reader-1   4 (1 celeb)                1                4          2
  reader-2   3 (0 celeb)                1                3          1
```

Read the `cricket-star` row against the `reader-2` row and the design justifies itself: the hybrid
turns a 12,000-write publish into a 1-write publish, and a reader who follows nobody famous still
pays exactly one lookup. Everything the hybrid gives up is in the `chef-anu` row — one extra write
per post for the author's own timeline, needed because a normal author might cross the threshold
later.

Section 5 asserts all three return the **identical** ordered post list for both readers, so the
cost differences are not being bought with different answers.

## Edge cases demonstrated

- **The threshold is a cliff, not a curve.** An author at 9,999 followers is fanned out on write;
  at 10,000 they are not. Real systems soften this (gradual migration, per-author flags) — the demo
  shows the raw rule the book describes.
- **Hybrid is strictly worse than write-fanout for small authors.** The per-author table shows
  401 vs 400 writes. Honest accounting; the win is entirely in the tail.
- **Read cost scales with celebrities followed, not followees.** `reader-1` follows 4 accounts and
  pays 2 lookups under hybrid, versus 4 under pure read-fanout.
- **Sliding window eviction.** The counter is driven through 120 simulated minutes with 4–8 events
  per minute (720 total). At the end the 10-minute window reports 68 across 11 retained buckets and
  the 1-hour window reports 368 across 61 — same events, different windows. Samples taken every 20
  simulated minutes show the 10-minute count going flat once its window fills while the 1-hour
  count keeps climbing until t+60min.
- **Bucket boundary arithmetic.** `evictOlderThan` compares integer bucket keys, so the retained
  count is window-minutes **+1** (11, not 10) — the partially-elapsed current minute counts.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.feedfanout.FeedFanoutDemo
```

Six sections print: the graph, write amplification, per-author publish cost, per-reader read cost,
the equality check across strategies, and the sliding-window counter. The whole run takes a couple
of seconds — building 12,000 follower edges three times is the slowest part.
