package com.codivora.education.cachestrategies;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.IntStream;

public final class CacheStrategiesDemo {

  private static final long STORE_LATENCY_MILLIS = 120;
  private static final long STAMPEDE_LATENCY_MILLIS = 60;
  private static final int STAMPEDE_THREADS = 16;

  private CacheStrategiesDemo() {}

  public static void main(String[] args) throws InterruptedException {
    demonstrateCacheAside();
    demonstrateWriteThrough();
    demonstrateWriteBehind();
    demonstrateStampede();
  }

  private static void demonstrateCacheAside() {
    BackingStore store = new BackingStore(STORE_LATENCY_MILLIS);
    store.seed("product:1", "Mechanical Keyboard");
    CacheAside cache = new CacheAside(store);

    System.out.println("=== 1. Cache-aside (lazy loading) ===");
    Timed firstRead = timedGet(cache::get, "product:1");
    System.out.printf(
        "  first read  (miss) -> %-24s %4d ms, store reads=%d%n",
        firstRead.value(), firstRead.millis(), store.readCount());

    List<Long> hitTimings =
        IntStream.range(0, 3)
            .mapToObj(attempt -> timedGet(cache::get, "product:1").millis())
            .toList();
    System.out.println(
        "  next 3 reads (hits) -> " + hitTimings + " ms, store reads still = " + store.readCount());
    System.out.printf(
        "  hits=%d misses=%d hitRatio=%.0f%%%n",
        cache.hitCount(),
        cache.missCount(),
        100.0 * cache.hitCount() / (cache.hitCount() + cache.missCount()));

    long updateMillis = timed(() -> cache.put("product:1", "Mechanical Keyboard v2"));
    System.out.printf("  write invalidates the entry -> put took %d ms%n", updateMillis);
    Timed reread = timedGet(cache::get, "product:1");
    System.out.printf(
        "  re-read after invalidation (miss again) -> %s in %d ms%n",
        reread.value(), reread.millis());
    System.out.println("  first-read penalty is the price of cache-aside: the cache never");
    System.out.println("  holds anything nobody asked for, and stale data self-heals.");
  }

  private static void demonstrateWriteThrough() {
    BackingStore store = new BackingStore(STORE_LATENCY_MILLIS);
    WriteThroughCache cache = new WriteThroughCache(store);

    System.out.println();
    System.out.println("=== 2. Write-through ===");
    long writeMillis = timed(() -> cache.put("product:2", "Standing Desk"));
    System.out.printf("  put -> %d ms (caller pays the store write synchronously)%n", writeMillis);
    System.out.println("  entry cached immediately? " + cache.isCached("product:2"));
    System.out.println(
        "  durable in store immediately? " + store.snapshot().containsKey("product:2"));
    Timed read = timedGet(cache::get, "product:2");
    System.out.printf(
        "  read right after write -> %s in %d ms (no store read at all)%n",
        read.value(), read.millis());
    System.out.printf("  store reads=%d writes=%d%n", store.readCount(), store.writeCount());
  }

  private static void demonstrateWriteBehind() throws InterruptedException {
    BackingStore store = new BackingStore(STORE_LATENCY_MILLIS);
    System.out.println();
    System.out.println("=== 3. Write-behind (write-back) ===");
    try (WriteBehindCache cache = new WriteBehindCache(store)) {
      long writeMillis =
          timed(
              () ->
                  IntStream.rangeClosed(1, 5)
                      .forEach(index -> cache.put("order:" + index, "PLACED-" + index)));
      System.out.printf(
          "  5 puts returned in %d ms total (caller never waits for the store)%n", writeMillis);
      System.out.printf(
          "  immediately after: store writes=%d, queue pending=%d%n",
          store.writeCount(), cache.pendingWrites());
      System.out.println(
          "  cache already serves the new value: " + cache.get("order:3").orElse("?"));

      IntStream.rangeClosed(1, 4)
          .forEach(
              tick -> {
                sleepQuietly(200);
                System.out.printf(
                    "  t+%3d ms -> store writes=%d, queue pending=%d%n",
                    tick * 200, store.writeCount(), cache.pendingWrites());
              });
    }
    System.out.printf(
        "  after close (flush drained): store writes=%d, rows=%d%n",
        store.writeCount(), store.snapshot().size());
    System.out.println("  trade-off: fastest writes, but data lives only in memory until the");
    System.out.println("  flusher catches up - a crash in that window loses the tail.");
  }

  private static void demonstrateStampede() throws InterruptedException {
    System.out.println();
    System.out.println(
        "=== 4. Cache stampede on one hot key, " + STAMPEDE_THREADS + " concurrent readers ===");

    BackingStore naiveStore = new BackingStore(STAMPEDE_LATENCY_MILLIS);
    naiveStore.seed("hot:homepage", "TRENDING-FEED");
    CacheAside naive = new CacheAside(naiveStore);
    hammer(key -> naive.get(key).orElse("?"));
    System.out.printf(
        "  WITHOUT coalescing -> backing store hit %d times (expected ~%d)%n",
        naiveStore.readCount(), STAMPEDE_THREADS);

    BackingStore singleFlightStore = new BackingStore(STAMPEDE_LATENCY_MILLIS);
    singleFlightStore.seed("hot:homepage", "TRENDING-FEED");
    CoalescingCacheAside coalescing = new CoalescingCacheAside(singleFlightStore);
    hammer(key -> coalescing.get(key).orElse("?"));
    System.out.printf(
        "  WITH per-key coalescing -> backing store hit %d time(s)%n",
        singleFlightStore.readCount());
    System.out.printf(
        "  loader invocations=%d, fast-path hits=%d "
            + "(all %d threads arrived before the value existed)%n",
        coalescing.missCount(), coalescing.hitCount(), STAMPEDE_THREADS);
    System.out.println("  cached after the storm: " + coalescing.snapshot());
    System.out.println("  the hot key is loaded exactly once; every other thread waits on that");
    System.out.println("  single load instead of piling onto the database.");
  }

  private static void hammer(Function<String, String> reader) throws InterruptedException {
    CountDownLatch startGate = new CountDownLatch(1);
    CountDownLatch finished = new CountDownLatch(STAMPEDE_THREADS);
    try (ExecutorService pool = Executors.newFixedThreadPool(STAMPEDE_THREADS)) {
      IntStream.range(0, STAMPEDE_THREADS)
          .forEach(
              worker ->
                  pool.execute(
                      () -> {
                        awaitQuietly(startGate);
                        reader.apply("hot:homepage");
                        finished.countDown();
                      }));
      startGate.countDown();
      finished.await(10, TimeUnit.SECONDS);
    }
  }

  private static Timed timedGet(Function<String, Optional<String>> reader, String key) {
    long start = System.nanoTime();
    String value = reader.apply(key).orElse("<absent>");
    return new Timed(value, (System.nanoTime() - start) / 1_000_000);
  }

  private static long timed(Runnable action) {
    long start = System.nanoTime();
    action.run();
    return (System.nanoTime() - start) / 1_000_000;
  }

  private static void sleepQuietly(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private static void awaitQuietly(CountDownLatch gate) {
    try {
      gate.await();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private record Timed(String value, long millis) {}
}
