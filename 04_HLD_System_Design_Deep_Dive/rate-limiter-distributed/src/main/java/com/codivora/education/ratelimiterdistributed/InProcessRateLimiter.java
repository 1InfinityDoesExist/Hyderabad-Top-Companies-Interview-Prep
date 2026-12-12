package com.codivora.education.ratelimiterdistributed;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class InProcessRateLimiter implements RateLimiter {

  private final Map<String, TokenBucket> bucketsByClient = new ConcurrentHashMap<>();
  private final long limit;
  private final Duration window;

  public InProcessRateLimiter(long limit, Duration window) {
    this.limit = limit;
    this.window = window;
  }

  @Override
  public boolean allow(String clientId) {
    return bucketsByClient
        .computeIfAbsent(clientId, key -> new TokenBucket(limit, window))
        .tryConsume();
  }

  @Override
  public String describe() {
    return "in-process token bucket (" + limit + " per " + window.toMillis() + " ms, local heap)";
  }

  public long remainingFor(String clientId) {
    TokenBucket bucket = bucketsByClient.get(clientId);
    return bucket == null ? limit : bucket.availableTokens();
  }
}
