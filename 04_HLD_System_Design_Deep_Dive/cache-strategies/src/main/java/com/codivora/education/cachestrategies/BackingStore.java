package com.codivora.education.cachestrategies;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class BackingStore {

  private final Map<String, String> rows = new ConcurrentHashMap<>();
  private final AtomicInteger reads = new AtomicInteger();
  private final AtomicInteger writes = new AtomicInteger();
  private final long latencyMillis;

  public BackingStore(long latencyMillis) {
    this.latencyMillis = latencyMillis;
  }

  public String read(String key) {
    reads.incrementAndGet();
    simulateNetworkAndDisk();
    return rows.get(key);
  }

  public void write(String key, String value) {
    writes.incrementAndGet();
    simulateNetworkAndDisk();
    rows.put(key, value);
  }

  public void seed(String key, String value) {
    rows.put(key, value);
  }

  public int readCount() {
    return reads.get();
  }

  public int writeCount() {
    return writes.get();
  }

  public void resetCounters() {
    reads.set(0);
    writes.set(0);
  }

  public Map<String, String> snapshot() {
    return Map.copyOf(rows);
  }

  private void simulateNetworkAndDisk() {
    try {
      Thread.sleep(latencyMillis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("backing store call interrupted", e);
    }
  }
}
