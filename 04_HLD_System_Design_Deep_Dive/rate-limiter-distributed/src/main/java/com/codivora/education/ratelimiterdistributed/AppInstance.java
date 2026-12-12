package com.codivora.education.ratelimiterdistributed;

import java.util.concurrent.atomic.AtomicInteger;

public final class AppInstance {

  private final String name;
  private final RateLimiter rateLimiter;
  private final AtomicInteger admitted = new AtomicInteger();
  private final AtomicInteger rejected = new AtomicInteger();

  public AppInstance(String name, RateLimiter rateLimiter) {
    this.name = name;
    this.rateLimiter = rateLimiter;
  }

  public void handle(String clientId) {
    if (rateLimiter.allow(clientId)) {
      admitted.incrementAndGet();
    } else {
      rejected.incrementAndGet();
    }
  }

  public String name() {
    return name;
  }

  public int admitted() {
    return admitted.get();
  }

  public int rejected() {
    return rejected.get();
  }

  public RateLimiter rateLimiter() {
    return rateLimiter;
  }
}
