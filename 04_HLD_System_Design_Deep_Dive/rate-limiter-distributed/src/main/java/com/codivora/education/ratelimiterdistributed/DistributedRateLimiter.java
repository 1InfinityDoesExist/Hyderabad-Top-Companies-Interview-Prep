package com.codivora.education.ratelimiterdistributed;

import java.util.concurrent.atomic.AtomicLong;

public final class DistributedRateLimiter implements RateLimiter {

  private final SharedCounterStore store;
  private final FailureMode failureMode;
  private final AtomicLong storeFailures = new AtomicLong();

  public DistributedRateLimiter(SharedCounterStore store, FailureMode failureMode) {
    this.store = store;
    this.failureMode = failureMode;
  }

  @Override
  public boolean allow(String clientId) {
    try {
      return store.checkAndDecrement(clientId);
    } catch (SharedStoreUnavailableException e) {
      storeFailures.incrementAndGet();
      return failureMode.admitOnStoreFailure();
    }
  }

  @Override
  public String describe() {
    return "shared counter store (" + store.limit() + " global, " + failureMode + ")";
  }

  public long storeFailures() {
    return storeFailures.get();
  }
}
