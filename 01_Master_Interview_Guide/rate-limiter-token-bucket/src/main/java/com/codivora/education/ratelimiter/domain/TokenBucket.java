package com.codivora.education.ratelimiter.domain;

import java.util.concurrent.atomic.AtomicReference;

public final class TokenBucket {

  private final int capacity;
  private final double refillTokensPerSecond;
  private final AtomicReference<BucketState> state;

  public TokenBucket(int capacity, double refillTokensPerSecond) {
    this.capacity = capacity;
    this.refillTokensPerSecond = refillTokensPerSecond;
    this.state = new AtomicReference<>(new BucketState(capacity, System.nanoTime()));
  }

  public boolean tryConsume() {
    while (true) {
      BucketState current = state.get();
      long now = System.nanoTime();
      double elapsedSeconds = (now - current.lastRefillNanos()) / 1_000_000_000.0;
      double refilled =
          Math.min(capacity, current.tokens() + elapsedSeconds * refillTokensPerSecond);
      if (refilled < 1.0) {
        if (state.compareAndSet(current, new BucketState(refilled, now))) {
          return false;
        }
        continue;
      }
      if (state.compareAndSet(current, new BucketState(refilled - 1.0, now))) {
        return true;
      }
    }
  }

  private record BucketState(double tokens, long lastRefillNanos) {}
}
