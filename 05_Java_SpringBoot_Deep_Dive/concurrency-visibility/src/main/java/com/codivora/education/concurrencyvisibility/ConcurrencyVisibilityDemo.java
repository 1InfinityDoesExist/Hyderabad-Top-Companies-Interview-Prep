package com.codivora.education.concurrencyvisibility;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;
import java.util.stream.IntStream;

public final class ConcurrencyVisibilityDemo {

  private static final int THREADS = 8;
  private static final int INCREMENTS_EACH = 50_000;
  private static final int SINGLETON_RACERS = 64;

  private ConcurrencyVisibilityDemo() {}

  public static void main(String[] args) throws InterruptedException {
    printLostUpdates();
    printFlagVisibility();
    printDoubleCheckedLocking();
  }

  private static void printLostUpdates() throws InterruptedException {
    System.out.printf(
        "=== 1. volatile does NOT make ++ atomic (%d threads x %,d) ===%n",
        THREADS, INCREMENTS_EACH);
    new VisibilityDemo().runAll(THREADS, INCREMENTS_EACH);
    System.out.println("  volatile guarantees VISIBILITY of a write, not ATOMICITY of a");
    System.out.println("  read-modify-write. counter++ is three bytecodes: getfield, iadd,");
    System.out.println("  putfield - two threads can read the same value and both write back");
    System.out.println("  the same increment. AtomicInteger uses a CAS loop; synchronized");
    System.out.println("  makes the whole sequence mutually exclusive. Both are correct.");
    System.out.println();
  }

  private static void printFlagVisibility() throws InterruptedException {
    System.out.println("=== 2. What volatile IS for: publishing a stop flag ===");
    FlagVisibility flags = new FlagVisibility();
    SpinOutcome volatileRun = flags.spinOnVolatileFlag(200, 2_000);
    System.out.println("  volatile boolean stop -> " + volatileRun.describe());
    SpinOutcome plainRun = flags.spinOnPlainFlag(200, 2_000);
    System.out.println("  plain    boolean stop -> " + plainRun.describe());
    if (plainRun.noticedTheFlag()) {
      System.out.println("  NOTE: on this JVM the plain read happened to become visible. That is");
      System.out.println("  luck, not a guarantee - the JIT is ALLOWED to hoist a non-volatile");
      System.out.println("  field read out of the loop and spin on a register forever.");
    } else {
      System.out.println("  the JIT hoisted the non-volatile read out of the loop and the thread");
      System.out.println("  now spins on a stale register. It is a daemon thread, so the JVM");
      System.out.println("  still exits - in production this is a pegged core that never stops.");
    }
    System.out.println();
  }

  private static void printDoubleCheckedLocking() throws InterruptedException {
    System.out.println("=== 3. Double-checked locking, with and without volatile ===");
    System.out.printf(
        "  ConfigHolder.getInstance()        -> %s%n", ConfigHolder.getInstance().settings());
    System.out.printf(
        "  BrokenConfigHolder.getInstance()  -> %s%n", BrokenConfigHolder.getInstance().settings());
    System.out.printf(
        "  single-threaded constructions: volatile=%d, non-volatile=%d%n",
        ConfigHolder.constructions(), BrokenConfigHolder.constructions());

    Set<Object> volatileIdentities = raceFor(ConfigHolder::getInstance);
    Set<Object> brokenIdentities = raceFor(BrokenConfigHolder::getInstance);
    System.out.printf(
        "  %d racing threads -> distinct instances: volatile=%d, non-volatile=%d%n",
        SINGLETON_RACERS, volatileIdentities.size(), brokenIdentities.size());
    System.out.printf(
        "  total constructions: volatile=%d, non-volatile=%d%n",
        ConfigHolder.constructions(), BrokenConfigHolder.constructions());
    System.out.println("  BOTH look correct here, and that is the honest result: the hazard the");
    System.out.println("  volatile prevents cannot be forced on demand. Without it, the JMM lets");
    System.out.println("  `instance = new ConfigHolder()` publish the reference BEFORE the");
    System.out.println("  constructor's writes, so another thread can return a half-built object");
    System.out.println("  through the first (unsynchronized) null check. Whether that reordering");
    System.out.println("  happens depends on the CPU, the JIT tier and the field layout - it is a");
    System.out.println("  legal-but-rare outcome, not something a demo can reproduce on command.");
  }

  private static Set<Object> raceFor(Supplier<Object> factory) throws InterruptedException {
    Set<Object> identities = ConcurrentHashMap.newKeySet();
    ExecutorService pool = Executors.newFixedThreadPool(SINGLETON_RACERS);
    CountDownLatch ready = new CountDownLatch(SINGLETON_RACERS);
    CountDownLatch start = new CountDownLatch(1);
    CountDownLatch done = new CountDownLatch(SINGLETON_RACERS);
    IntStream.range(0, SINGLETON_RACERS)
        .forEach(
            thread ->
                pool.submit(
                    () -> {
                      ready.countDown();
                      try {
                        start.await();
                      } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                      }
                      identities.add(factory.get());
                      done.countDown();
                    }));
    ready.await();
    start.countDown();
    done.await();
    pool.shutdown();
    return identities;
  }
}
