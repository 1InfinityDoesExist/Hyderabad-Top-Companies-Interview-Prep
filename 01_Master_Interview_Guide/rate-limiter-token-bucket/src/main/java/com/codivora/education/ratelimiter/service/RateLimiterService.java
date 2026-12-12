package com.codivora.education.ratelimiter.service;

import com.codivora.education.ratelimiter.domain.TokenBucket;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class RateLimiterService {

  private static final int BUCKET_CAPACITY = 10;
  private static final double REFILL_TOKENS_PER_SECOND = 5.0;

  private final ConcurrentHashMap<String, TokenBucket> buckets = new ConcurrentHashMap<>();

  public boolean tryConsume(String clientId) {
    TokenBucket bucket =
        buckets.computeIfAbsent(
            clientId, id -> new TokenBucket(BUCKET_CAPACITY, REFILL_TOKENS_PER_SECOND));
    return bucket.tryConsume();
  }
}
