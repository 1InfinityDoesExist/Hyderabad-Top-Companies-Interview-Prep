package com.codivora.education.concurrentcollections;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

public final class ConcurrentCollectionsDemo {

  private static final int THREAD_COUNT = 8;
  private static final int INCREMENTS_PER_THREAD = 200_000;
  private static final List<String> KEYS = List.of("alpha", "beta", "gamma", "delta", "epsilon");

  private ConcurrentCollectionsDemo() {}

  static void incrementUnsafe(Map<String, Integer> counts, String key) {
    Integer current = counts.get(key);
    counts.put(key, current == null ? 1 : current + 1);
  }

  static void incrementWithExternalLock(Map<String, Integer> counts, String key) {
    synchronized (counts) {
      Integer current = counts.get(key);
      counts.put(key, current == null ? 1 : current + 1);
    }
  }

  static void incrementAtomically(ConcurrentHashMap<String, Integer> counts, String key) {
    counts.merge(key, 1, Integer::sum);
  }

  static long runWorkload(Runnable perThreadWork) throws InterruptedException {
    ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
    List<Callable<Void>> tasks =
        IntStream.range(0, THREAD_COUNT)
            .<Callable<Void>>mapToObj(
                threadIndex ->
                    () -> {
                      perThreadWork.run();
                      return null;
                    })
            .toList();
    long start = System.nanoTime();
    executor.invokeAll(tasks);
    long elapsed = System.nanoTime() - start;
    executor.shutdown();
    return elapsed;
  }

  static void demonstrateHashMapRace() throws InterruptedException {
    Map<String, Integer> counts = new HashMap<>();
    long elapsedNanos =
        runWorkload(
            () -> {
              for (int i = 0; i < INCREMENTS_PER_THREAD; i++) {
                incrementUnsafe(counts, KEYS.get(i % KEYS.size()));
              }
            });
    report("plain HashMap, no synchronization (check-then-act race)", counts, elapsedNanos);
  }

  static void demonstrateSynchronizedMap() throws InterruptedException {
    Map<String, Integer> counts = Collections.synchronizedMap(new HashMap<>());
    long elapsedNanos =
        runWorkload(
            () -> {
              for (int i = 0; i < INCREMENTS_PER_THREAD; i++) {
                incrementWithExternalLock(counts, KEYS.get(i % KEYS.size()));
              }
            });
    report("Collections.synchronizedMap, one global lock", counts, elapsedNanos);
  }

  static void demonstrateConcurrentHashMap() throws InterruptedException {
    ConcurrentHashMap<String, Integer> counts = new ConcurrentHashMap<>();
    long elapsedNanos =
        runWorkload(
            () -> {
              for (int i = 0; i < INCREMENTS_PER_THREAD; i++) {
                incrementAtomically(counts, KEYS.get(i % KEYS.size()));
              }
            });
    report("ConcurrentHashMap, per-key atomic merge", counts, elapsedNanos);
  }

  private static void report(String label, Map<String, Integer> counts, long elapsedNanos) {
    long expected = (long) THREAD_COUNT * INCREMENTS_PER_THREAD;
    long actual = counts.values().stream().mapToLong(Integer::longValue).sum();
    System.out.println("=== " + label + " ===");
    System.out.println("expected total -> " + expected);
    System.out.println(
        "actual total   -> "
            + actual
            + (actual == expected ? "  (correct)" : "  (WRONG, lost updates)"));
    System.out.printf("elapsed ms     -> %.2f%n", elapsedNanos / 1_000_000.0);
    System.out.println("per-key counts -> " + counts);
    System.out.println();
  }

  public static void main(String[] args) throws InterruptedException {
    demonstrateHashMapRace();
    demonstrateSynchronizedMap();
    demonstrateConcurrentHashMap();
  }
}
