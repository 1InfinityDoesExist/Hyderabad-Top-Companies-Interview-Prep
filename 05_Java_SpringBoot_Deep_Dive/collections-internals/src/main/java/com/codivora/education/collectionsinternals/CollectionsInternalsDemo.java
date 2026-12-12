package com.codivora.education.collectionsinternals;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

public final class CollectionsInternalsDemo {

  private static final int THREADS = 8;
  private static final int INCREMENTS_EACH = 20_000;
  private static final String HOT_KEY = "product:42:views";

  private CollectionsInternalsDemo() {}

  public static void main(String[] args) throws InterruptedException {
    printHashSpreading();
    printResize();
    printCollision();
    printConcurrentCounters();
    printEqualsHashCodeContract();
    printLruCache();
  }

  private static void printHashSpreading() {
    System.out.println("=== 1. spread(h) = h ^ (h >>> 16), index = h & (capacity - 1) ===");
    System.out.printf("  %-14s %12s %12s %10s%n", "key", "hashCode", "spread", "index@16");
    List.of("bangalore", "hyderabad", "chennai", "pune")
        .forEach(
            key -> {
              int raw = key.hashCode();
              int spread = SimpleHashMap.spread(key);
              System.out.printf("  %-14s %12d %12d %10d%n", key, raw, spread, spread & 15);
            });
    System.out.println("  masking with capacity-1 only looks at the LOW bits, so without the");
    System.out.println("  xor-shift two keys differing only in their HIGH bits would collide.");
    System.out.println();
  }

  private static void printResize() {
    System.out.println("=== 2. Resize and rehash at load factor 0.75 ===");
    SimpleHashMap<String, String> map = new SimpleHashMap<>(4);
    System.out.printf("  start: capacity=%d threshold=%d%n", map.capacity(), map.resizeThreshold());
    IntStream.rangeClosed(1, 8)
        .forEach(
            index -> {
              int before = map.capacity();
              map.put("key-" + index, "value-" + index);
              int after = map.capacity();
              System.out.printf(
                  "  put #%d -> size=%d capacity=%d%s%n",
                  index,
                  map.size(),
                  after,
                  before == after ? "" : "   <- RESIZED, all keys rehashed");
            });
    System.out.println("  every entry keeps its cached hash, so resize is a relink, not a rehash");
    System.out.println("  of the key objects - hashCode() is never called again.");
    System.out.println();
  }

  private static void printCollision() {
    System.out.println("=== 3. A deliberate collision: two keys, one bucket ===");
    SimpleHashMap<Integer, String> map = new SimpleHashMap<>(16);
    map.put(1, "first");
    map.put(17, "seventeenth");
    System.out.printf(
        "  key 1  -> spread=%d bucket=%d%n", SimpleHashMap.spread(1), map.bucketOf(1));
    System.out.printf(
        "  key 17 -> spread=%d bucket=%d%n", SimpleHashMap.spread(17), map.bucketOf(17));
    System.out.printf(
        "  chain length at bucket %d = %d%n", map.bucketOf(1), map.chainLengthAt(map.bucketOf(1)));
    System.out.printf("  get(1)  = %s%n", map.get(1));
    System.out.printf("  get(17) = %s%n", map.get(17));
    System.out.println("  collision is not corruption: the bucket holds a chain and equals()");
    System.out.println("  picks the right node. Collisions only cost time, never correctness.");
    System.out.println();
  }

  private static void printConcurrentCounters() throws InterruptedException {
    System.out.printf(
        "=== 4. ConcurrentHashMap: get-then-put vs merge (%d threads x %,d) ===%n",
        THREADS, INCREMENTS_EACH);
    int expected = THREADS * INCREMENTS_EACH;

    ConcurrentCounters wrong = new ConcurrentCounters();
    hammer(wrong, true);
    ConcurrentCounters correct = new ConcurrentCounters();
    hammer(correct, false);

    System.out.printf("  expected            : %,d%n", expected);
    System.out.printf(
        "  incrementWrong      : %,d   (lost %,d updates)%n",
        wrong.countOf(HOT_KEY), expected - wrong.countOf(HOT_KEY));
    System.out.printf("  incrementCorrect    : %,d%n", correct.countOf(HOT_KEY));
    System.out.println("  ConcurrentHashMap makes each get and each put atomic, but NOT the");
    System.out.println("  read-modify-write between them. merge() does the whole thing inside");
    System.out.println("  the bin lock, so nothing can interleave.");
    System.out.println();
  }

  private static void hammer(ConcurrentCounters counters, boolean useWrongVariant)
      throws InterruptedException {
    ExecutorService pool = Executors.newFixedThreadPool(THREADS);
    CountDownLatch ready = new CountDownLatch(THREADS);
    CountDownLatch start = new CountDownLatch(1);
    CountDownLatch done = new CountDownLatch(THREADS);
    IntStream.range(0, THREADS)
        .forEach(
            thread ->
                pool.submit(
                    () -> {
                      ready.countDown();
                      awaitQuietly(start);
                      IntStream.range(0, INCREMENTS_EACH)
                          .forEach(
                              index -> {
                                if (useWrongVariant) {
                                  counters.incrementWrong(HOT_KEY);
                                } else {
                                  counters.incrementCorrect(HOT_KEY);
                                }
                              });
                      done.countDown();
                    }));
    ready.await();
    start.countDown();
    done.await();
    pool.shutdown();
  }

  private static void awaitQuietly(CountDownLatch latch) {
    try {
      latch.await();
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
    }
  }

  private static void printEqualsHashCodeContract() {
    System.out.println("=== 5. equals() without hashCode(): the key that vanishes ===");
    Map<BadKey, String> broken = new HashMap<>();
    BadKey stored = new BadKey("A1");
    BadKey lookup = new BadKey("A1");
    broken.put(stored, "value");
    System.out.printf("  lookup.equals(stored) = %s%n", lookup.equals(stored));
    System.out.printf("  stored.hashCode()     = %d%n", stored.hashCode());
    System.out.printf(
        "  lookup.hashCode()     = %d   <- identity hash, different object%n", lookup.hashCode());
    System.out.printf(
        "  broken.get(lookup)    = %s   <- WRONG BUCKET, entry unreachable%n", broken.get(lookup));
    System.out.printf(
        "  broken.containsKey(lookup) = %s, yet map size = %d%n",
        broken.containsKey(lookup), broken.size());

    Map<GoodKey, String> fixed = new HashMap<>();
    GoodKey storedGood = new GoodKey("A1");
    GoodKey lookupGood = new GoodKey("A1");
    fixed.put(storedGood, "value");
    System.out.printf(
        "  GoodKey adds hashCode(): %d == %d -> %s%n",
        storedGood.hashCode(),
        lookupGood.hashCode(),
        storedGood.hashCode() == lookupGood.hashCode());
    System.out.printf("  fixed.get(lookupGood) = %s%n", fixed.get(lookupGood));
    System.out.println("  the contract is one-directional: equal objects MUST have equal hash");
    System.out.println("  codes. Break it and the entry is still in the map, just unfindable.");
    System.out.println();
  }

  private static void printLruCache() {
    System.out.println("=== 6. LruCache extends LinkedHashMap (access order) ===");
    LruCache<String, String> cache = new LruCache<>(3);
    cache.put("a", "alpha");
    cache.put("b", "bravo");
    cache.put("c", "charlie");
    System.out.println("  after put a,b,c        -> " + cache.keySet());
    cache.get("a");
    System.out.println("  after get(a)           -> " + cache.keySet() + "   (a moved to newest)");
    cache.put("d", "delta");
    System.out.println("  after put d            -> " + cache.keySet() + "   (b evicted, not a)");
    System.out.printf("  get(b) = %s, size = %d%n", cache.get("b"), cache.size());
    System.out.println("  super(capacity, 0.75f, true) is the whole trick: the third argument");
    System.out.println("  switches the linked list from insertion order to access order, and");
    System.out.println("  removeEldestEntry decides when the head is dropped.");
  }
}
