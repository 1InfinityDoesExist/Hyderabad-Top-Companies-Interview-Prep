package com.codivora.education.ratelimiterdistributed;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.IntStream;

public final class RateLimiterDistributedDemo {

  private static final String CLIENT = "tenant:acme";
  private static final long GLOBAL_LIMIT = 100;
  private static final Duration WINDOW = Duration.ofMinutes(1);
  private static final int REQUESTS_PER_INSTANCE = 150;
  private static final int INSTANCE_COUNT = 3;

  private RateLimiterDistributedDemo() {}

  public static void main(String[] args) throws InterruptedException {
    demonstrateInProcessOverAdmission();
    demonstrateSharedCounter();
    demonstrateSharedCounterUnderConcurrency();
    demonstrateFailOpenAndFailClosed();
    demonstrateRefill();
  }

  private static void demonstrateInProcessOverAdmission() {
    System.out.println("=== 1. In-process limiter behind a load balancer ===");
    System.out.println("Policy: " + GLOBAL_LIMIT + " requests/minute for " + CLIENT);
    List<AppInstance> instances =
        instancesWith(index -> new InProcessRateLimiter(GLOBAL_LIMIT, WINDOW));
    System.out.println("Each instance runs: " + instances.get(0).rateLimiter().describe());

    driveRoundRobin(instances);
    printOutcome(instances);

    long admitted = totalAdmitted(instances);
    System.out.printf(
        "  nominal global limit = %d, actually admitted = %d -> %.1fx " + "over-admission%n",
        GLOBAL_LIMIT, admitted, (double) admitted / GLOBAL_LIMIT);
    System.out.println("  each instance honours the policy locally and the fleet violates it,");
    System.out.println("  because no instance can see the other two.");
  }

  private static void demonstrateSharedCounter() {
    System.out.println();
    System.out.println("=== 2. Shared counter store (the Redis stand-in) ===");
    SharedCounterStore store = new SharedCounterStore(GLOBAL_LIMIT);
    List<AppInstance> instances =
        instancesWith(index -> new DistributedRateLimiter(store, FailureMode.FAIL_CLOSED));
    System.out.println("Each instance runs: " + instances.get(0).rateLimiter().describe());

    driveRoundRobin(instances);
    printOutcome(instances);

    System.out.printf(
        "  nominal global limit = %d, actually admitted = %d -> capped correctly%n",
        GLOBAL_LIMIT, totalAdmitted(instances));
    System.out.printf(
        "  store round-trips = %d, tokens left for %s = %d%n",
        store.roundTrips(), CLIENT, store.remainingFor(CLIENT));
    System.out.println("  the cost of correctness is one network hop per request.");
  }

  private static void demonstrateSharedCounterUnderConcurrency() throws InterruptedException {
    System.out.println();
    System.out.println("=== 3. Same shared store, 3 instances hammering it concurrently ===");
    SharedCounterStore store = new SharedCounterStore(GLOBAL_LIMIT);
    List<AppInstance> instances =
        instancesWith(index -> new DistributedRateLimiter(store, FailureMode.FAIL_CLOSED));

    CountDownLatch startGate = new CountDownLatch(1);
    CountDownLatch finished = new CountDownLatch(INSTANCE_COUNT);
    try (ExecutorService pool = Executors.newFixedThreadPool(INSTANCE_COUNT)) {
      instances.forEach(
          instance ->
              pool.execute(
                  () -> {
                    awaitQuietly(startGate);
                    IntStream.range(0, REQUESTS_PER_INSTANCE)
                        .forEach(request -> instance.handle(CLIENT));
                    finished.countDown();
                  }));
      startGate.countDown();
      finished.await(30, TimeUnit.SECONDS);
    }

    printOutcome(instances);
    System.out.printf(
        "  admitted under race = %d (must still be exactly %d)%n",
        totalAdmitted(instances), GLOBAL_LIMIT);
    System.out.println("  compare-and-set inside checkAndDecrement is what holds the line;");
    System.out.println("  a read-then-write pair here would leak extra admissions.");
  }

  private static void demonstrateFailOpenAndFailClosed() {
    System.out.println();
    System.out.println("=== 4. What happens when the shared store goes down ===");
    List.of(FailureMode.FAIL_OPEN, FailureMode.FAIL_CLOSED)
        .forEach(
            mode -> {
              SharedCounterStore store = new SharedCounterStore(GLOBAL_LIMIT);
              DistributedRateLimiter limiter = new DistributedRateLimiter(store, mode);
              AppInstance instance = new AppInstance("app-1", limiter);

              IntStream.range(0, 20).forEach(request -> instance.handle(CLIENT));
              int admittedWhileHealthy = instance.admitted();

              store.markUnavailable();
              IntStream.range(0, 50).forEach(request -> instance.handle(CLIENT));

              System.out.printf(
                  "  %-12s healthy admitted=%d, then store down: admitted=%d rejected=%d "
                      + "(store errors=%d)%n",
                  mode,
                  admittedWhileHealthy,
                  instance.admitted() - admittedWhileHealthy,
                  instance.rejected(),
                  limiter.storeFailures());
            });
    System.out.println(
        "  FAIL_OPEN keeps the product usable and gives up the limit (pick this for");
    System.out.println("  a public read API); FAIL_CLOSED protects the downstream and gives up");
    System.out.println("  availability (pick this for payments or anything that costs money).");
  }

  private static void demonstrateRefill() throws InterruptedException {
    System.out.println();
    System.out.println("=== 5. Token bucket refill (5 tokens per 500 ms) ===");
    TokenBucket bucket = new TokenBucket(5, Duration.ofMillis(500));
    long drained = IntStream.range(0, 5).filter(attempt -> bucket.tryConsume()).count();
    System.out.printf(
        "  drained %d tokens, next attempt allowed = %s, available = %d%n",
        drained, bucket.tryConsume(), bucket.availableTokens());
    Thread.sleep(300);
    System.out.printf(
        "  after 300 ms: available = %d, allowed = %s%n",
        bucket.availableTokens(), bucket.tryConsume());
    Thread.sleep(600);
    System.out.printf(
        "  after a further 600 ms: available = %d (capped at capacity 5)%n",
        bucket.availableTokens());
  }

  private static List<AppInstance> instancesWith(Function<Integer, RateLimiter> limiterFactory) {
    return IntStream.rangeClosed(1, INSTANCE_COUNT)
        .mapToObj(index -> new AppInstance("app-" + index, limiterFactory.apply(index)))
        .toList();
  }

  private static void driveRoundRobin(List<AppInstance> instances) {
    int totalRequests = REQUESTS_PER_INSTANCE * instances.size();
    IntStream.range(0, totalRequests)
        .forEach(request -> instances.get(request % instances.size()).handle(CLIENT));
  }

  private static void printOutcome(List<AppInstance> instances) {
    instances.forEach(
        instance ->
            System.out.printf(
                "  %-6s admitted=%4d rejected=%4d%n",
                instance.name(), instance.admitted(), instance.rejected()));
  }

  private static long totalAdmitted(List<AppInstance> instances) {
    return instances.stream().mapToLong(AppInstance::admitted).sum();
  }

  private static void awaitQuietly(CountDownLatch gate) {
    try {
      gate.await();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
