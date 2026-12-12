package com.codivora.education.ratelimiter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class TokenBucketRateLimiter implements RateLimiter {

  private final int capacity;
  private final long refillIntervalMillis;
  private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

  public TokenBucketRateLimiter(int capacity, long refillIntervalMillis) {
    this.capacity = capacity;
    this.refillIntervalMillis = refillIntervalMillis;
  }

  @Override
  public boolean tryAcquire(String clientKey) {
    Bucket bucket =
        buckets.computeIfAbsent(clientKey, k -> new Bucket(capacity, System.currentTimeMillis()));
    return bucket.tryConsume(capacity, refillIntervalMillis);
  }

  public int remainingTokens(String clientKey) {
    Bucket bucket = buckets.get(clientKey);
    return bucket == null ? capacity : bucket.tokens();
  }

  public int trackedClients() {
    return buckets.size();
  }

  private static final class Bucket {

    private final AtomicInteger tokens;
    private volatile long lastRefillTime;

    Bucket(int capacity, long now) {
      tokens = new AtomicInteger(capacity);
      lastRefillTime = now;
    }

    boolean tryConsume(int capacity, long refillIntervalMillis) {
      refillIfDue(capacity, refillIntervalMillis);
      return tokens.getAndUpdate(t -> t > 0 ? t - 1 : t) > 0;
    }

    int tokens() {
      return tokens.get();
    }

    private synchronized void refillIfDue(int capacity, long refillIntervalMillis) {
      long now = System.currentTimeMillis();
      if (now - lastRefillTime >= refillIntervalMillis) {
        tokens.set(capacity);
        lastRefillTime = now;
      }
    }
  }
}
