package com.codivora.education.resilience;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public final class ResiliencePatternsDemo {

  private static final int FAILURE_THRESHOLD = 3;
  private static final long OPEN_DURATION_MILLIS = 600;
  private static final long GATEWAY_LATENCY_MILLIS = 120;
  private static final long RETRY_BASE_DELAY_MILLIS = 100;

  private ResiliencePatternsDemo() {}

  public static void main(String[] args) {
    printCircuitBreaker();
    printRetryJitter();
    printRetryExhaustion();
    printLoadShedding();
  }

  private static void printCircuitBreaker() {
    System.out.println("=== 1. Circuit breaker: CLOSED -> OPEN -> HALF_OPEN -> CLOSED ===");
    FlakyPaymentGateway gateway = new FlakyPaymentGateway(GATEWAY_LATENCY_MILLIS);
    CircuitBreaker breaker = new CircuitBreaker(FAILURE_THRESHOLD, OPEN_DURATION_MILLIS);
    breaker.onTransition(transition -> System.out.println("    TRANSITION " + transition));
    System.out.printf(
        "  failureThreshold=%d openDuration=%d ms downstream latency=%d ms%n",
        FAILURE_THRESHOLD, OPEN_DURATION_MILLIS, GATEWAY_LATENCY_MILLIS);

    gateway.goDown();
    IntStream.rangeClosed(1, 5)
        .forEach(attempt -> invokeAndReport(breaker, gateway, "ORD-" + attempt, "call " + attempt));
    System.out.printf(
        "  downstream actually contacted %d times for 5 calls%n", gateway.callCount());
    System.out.println("  once OPEN, the fallback returns in microseconds and the failing");
    System.out.println("  dependency is left alone to recover - that is the whole point.");

    sleepQuietly(OPEN_DURATION_MILLIS + 80);
    System.out.println("  after the open window, still broken:");
    invokeAndReport(breaker, gateway, "ORD-6", "probe 1");

    sleepQuietly(OPEN_DURATION_MILLIS + 80);
    gateway.recover();
    System.out.println("  after the open window, downstream healthy again:");
    invokeAndReport(breaker, gateway, "ORD-7", "probe 2");
    invokeAndReport(breaker, gateway, "ORD-8", "call 8");

    System.out.println("  transitions recorded:");
    breaker.transitions().forEach(transition -> System.out.println("    " + transition));
    System.out.printf(
        "  final state=%s consecutiveFailures=%d%n",
        breaker.state(), breaker.consecutiveFailures());
    System.out.println();
  }

  private static void invokeAndReport(
      CircuitBreaker breaker, FlakyPaymentGateway gateway, String orderId, String label) {
    long startedAt = System.nanoTime();
    CircuitState before = breaker.state();
    String result = breaker.call(() -> gateway.charge(orderId), () -> "FALLBACK:queued-for-retry");
    long micros = (System.nanoTime() - startedAt) / 1_000;
    System.out.printf(
        "    %-8s state=%-9s -> %-24s took %6d us (%.1f ms)%n",
        label, before, result, micros, micros / 1000.0);
  }

  private static void printRetryJitter() {
    System.out.println("=== 2. Exponential backoff with jitter: the actual delays used ===");
    FlakyPaymentGateway gateway = new FlakyPaymentGateway(10);
    System.out.printf(
        "  base delay=%d ms, attempt n waits between %d and %d ms%n",
        RETRY_BASE_DELAY_MILLIS,
        RetryPolicy.minimumDelayFor(0, RETRY_BASE_DELAY_MILLIS),
        RetryPolicy.maximumDelayFor(0, RETRY_BASE_DELAY_MILLIS));
    System.out.printf("  %-6s %-34s %s%n", "run", "delays actually slept (ms)", "result");
    IntStream.rangeClosed(1, 4)
        .forEach(
            run -> {
              gateway.failNextCalls(3);
              List<Long> delays = new ArrayList<>();
              String result =
                  RetryPolicy.retryWithBackoff(
                      () -> gateway.charge("ORD-R" + run), 5, RETRY_BASE_DELAY_MILLIS, delays::add);
              System.out.printf("  %-6d %-34s %s%n", run, delays, result);
            });
    System.out.println("  the windows are [50,100] [100,200] [200,400] for attempts 0,1,2 -");
    System.out.println("  doubling each time, and jittered so a thundering herd of clients");
    System.out.println("  does not synchronise and hammer the recovering service in lockstep.");
    System.out.println();
  }

  private static void printRetryExhaustion() {
    System.out.println("=== 3. When retries run out, the exception propagates ===");
    FlakyPaymentGateway gateway = new FlakyPaymentGateway(10);
    gateway.goDown();
    List<Long> delays = new ArrayList<>();
    long startedAt = System.currentTimeMillis();
    try {
      RetryPolicy.retryWithBackoff(
          () -> gateway.charge("ORD-X"), 3, RETRY_BASE_DELAY_MILLIS, delays::add);
      System.out.println("  unexpectedly succeeded");
    } catch (RuntimeException failure) {
      System.out.printf(
          "  after 3 attempts (%d downstream calls, delays %s) -> %s: %s%n",
          gateway.callCount(), delays, failure.getClass().getSimpleName(), failure.getMessage());
    }
    System.out.printf("  total time spent: %d ms%n", System.currentTimeMillis() - startedAt);
    System.out.println("  note the third delay is slept AFTER the last attempt and buys");
    System.out.println("  nothing - a real policy skips the sleep on the final failure.");
    System.out.println();
  }

  private static void printLoadShedding() {
    System.out.println("=== 4. What the breaker is worth: downstream calls avoided ===");
    FlakyPaymentGateway unprotected = new FlakyPaymentGateway(GATEWAY_LATENCY_MILLIS);
    unprotected.goDown();
    long unprotectedStart = System.currentTimeMillis();
    IntStream.rangeClosed(1, 20)
        .forEach(
            attempt -> {
              try {
                unprotected.charge("ORD-U" + attempt);
              } catch (RuntimeException ignored) {
                return;
              }
            });
    long unprotectedMillis = System.currentTimeMillis() - unprotectedStart;

    FlakyPaymentGateway protectedGateway = new FlakyPaymentGateway(GATEWAY_LATENCY_MILLIS);
    protectedGateway.goDown();
    CircuitBreaker breaker = new CircuitBreaker(FAILURE_THRESHOLD, OPEN_DURATION_MILLIS);
    long protectedStart = System.currentTimeMillis();
    IntStream.rangeClosed(1, 20)
        .forEach(
            attempt ->
                breaker.call(() -> protectedGateway.charge("ORD-P" + attempt), () -> "FALLBACK"));
    long protectedMillis = System.currentTimeMillis() - protectedStart;

    System.out.printf("  %-14s %14s %14s%n", "", "downstream", "elapsed ms");
    System.out.printf(
        "  %-14s %14d %14d%n", "no breaker", unprotected.callCount(), unprotectedMillis);
    System.out.printf(
        "  %-14s %14d %14d%n", "with breaker", protectedGateway.callCount(), protectedMillis);
    System.out.printf(
        "  calls shed: %d of 20, time saved: %d ms%n",
        unprotected.callCount() - protectedGateway.callCount(),
        unprotectedMillis - protectedMillis);
    System.out.println("  the caller's threads are freed instead of piling up on a dead");
    System.out.println("  dependency - that is what stops one slow service taking down five.");
  }

  private static void sleepQuietly(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
    }
  }
}
