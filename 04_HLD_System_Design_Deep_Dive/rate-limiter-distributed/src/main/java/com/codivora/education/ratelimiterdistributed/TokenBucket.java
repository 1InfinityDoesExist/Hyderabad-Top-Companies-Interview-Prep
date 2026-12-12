package com.codivora.education.ratelimiterdistributed;

import java.time.Duration;

public final class TokenBucket {

  private final long capacity;
  private final long refillPeriodNanos;
  private double tokens;
  private long lastRefillNanos;

  public TokenBucket(long capacity, Duration refillPeriod) {
    if (capacity < 1) {
      throw new IllegalArgumentException("capacity must be at least 1");
    }
    this.capacity = capacity;
    this.refillPeriodNanos = refillPeriod.toNanos();
    this.tokens = capacity;
    this.lastRefillNanos = System.nanoTime();
  }

  public synchronized boolean tryConsume() {
    refill();
    if (tokens < 1.0) {
      return false;
    }
    tokens -= 1.0;
    return true;
  }

  public synchronized long availableTokens() {
    refill();
    return (long) Math.floor(tokens);
  }

  private void refill() {
    long now = System.nanoTime();
    long elapsed = now - lastRefillNanos;
    if (elapsed <= 0) {
      return;
    }
    double replenished = capacity * ((double) elapsed / refillPeriodNanos);
    tokens = Math.min(capacity, tokens + replenished);
    lastRefillNanos = now;
  }
}
