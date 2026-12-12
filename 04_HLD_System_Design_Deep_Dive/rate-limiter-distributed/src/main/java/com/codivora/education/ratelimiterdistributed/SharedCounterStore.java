package com.codivora.education.ratelimiterdistributed;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public final class SharedCounterStore {

  private final Map<String, AtomicLong> remainingByClient = new ConcurrentHashMap<>();
  private final long limit;
  private final AtomicLong roundTrips = new AtomicLong();
  private volatile boolean available = true;

  public SharedCounterStore(long limit) {
    this.limit = limit;
  }

  public boolean checkAndDecrement(String clientId) {
    roundTrips.incrementAndGet();
    if (!available) {
      throw new SharedStoreUnavailableException("shared counter store is unreachable");
    }
    AtomicLong counter = remainingByClient.computeIfAbsent(clientId, key -> new AtomicLong(limit));
    while (true) {
      long current = counter.get();
      if (current <= 0) {
        return false;
      }
      if (counter.compareAndSet(current, current - 1)) {
        return true;
      }
    }
  }

  public long remainingFor(String clientId) {
    AtomicLong counter = remainingByClient.get(clientId);
    return counter == null ? limit : counter.get();
  }

  public long roundTrips() {
    return roundTrips.get();
  }

  public long limit() {
    return limit;
  }

  public void markUnavailable() {
    available = false;
  }

  public void markAvailable() {
    available = true;
  }
}
