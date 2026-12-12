package com.codivora.education.cachestrategies;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class CoalescingCacheAside {

  private final ConcurrentHashMap<String, String> cache = new ConcurrentHashMap<>();
  private final BackingStore store;
  private final AtomicInteger hits = new AtomicInteger();
  private final AtomicInteger misses = new AtomicInteger();

  public CoalescingCacheAside(BackingStore store) {
    this.store = store;
  }

  public Optional<String> get(String key) {
    String cached = cache.get(key);
    if (cached != null) {
      hits.incrementAndGet();
      return Optional.of(cached);
    }
    return Optional.ofNullable(cache.computeIfAbsent(key, this::loadOnce));
  }

  public int hitCount() {
    return hits.get();
  }

  public int missCount() {
    return misses.get();
  }

  public Map<String, String> snapshot() {
    return Map.copyOf(cache);
  }

  private String loadOnce(String key) {
    misses.incrementAndGet();
    return store.read(key);
  }
}
