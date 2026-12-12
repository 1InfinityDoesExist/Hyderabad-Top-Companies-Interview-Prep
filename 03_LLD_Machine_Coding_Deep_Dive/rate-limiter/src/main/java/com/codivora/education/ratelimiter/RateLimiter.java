package com.codivora.education.ratelimiter;

public interface RateLimiter {

  boolean tryAcquire(String clientKey);
}
