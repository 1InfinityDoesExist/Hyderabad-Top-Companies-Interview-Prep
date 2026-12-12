package com.codivora.education.resilience;

import java.util.concurrent.atomic.AtomicInteger;

public class FlakyPaymentGateway {

  private final long latencyMillis;
  private final AtomicInteger calls = new AtomicInteger();
  private final AtomicInteger forcedFailures = new AtomicInteger();
  private volatile boolean healthy = true;

  public FlakyPaymentGateway(long latencyMillis) {
    this.latencyMillis = latencyMillis;
  }

  public String charge(String orderId) {
    calls.incrementAndGet();
    sleepQuietly(latencyMillis);
    if (forcedFailures.getAndUpdate(remaining -> Math.max(0, remaining - 1)) > 0) {
      throw new IllegalStateException("payment-gateway transient 503");
    }
    if (!healthy) {
      throw new IllegalStateException("payment-gateway 503");
    }
    return "CHARGED:" + orderId;
  }

  public void goDown() {
    healthy = false;
  }

  public void recover() {
    healthy = true;
    forcedFailures.set(0);
  }

  public void failNextCalls(int count) {
    forcedFailures.set(count);
  }

  public int callCount() {
    return calls.get();
  }

  public void resetCallCount() {
    calls.set(0);
  }

  public long latencyMillis() {
    return latencyMillis;
  }

  private static void sleepQuietly(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("interrupted", interrupted);
    }
  }
}
