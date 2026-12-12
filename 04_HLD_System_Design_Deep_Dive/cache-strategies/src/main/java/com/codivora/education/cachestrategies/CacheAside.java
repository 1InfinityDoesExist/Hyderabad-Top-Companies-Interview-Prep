package com.codivora.education.cachestrategies;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class CacheAside {

  private final Map<String, String> cache = new ConcurrentHashMap<>();
  private final BackingStore store;
  private final AtomicInteger hits = new AtomicInteger();
  private final AtomicInteger misses = new AtomicInteger();

  public CacheAside(BackingStore store) {
    this.store = store;
  }

  public Optional<String> get(String key) {
    String cached = cache.get(key);
    if (cached != null) {
      hits.incrementAndGet();
      return Optional.of(cached);
    }
    misses.incrementAndGet();
    String loaded = store.read(key);
    if (loaded != null) {
      cache.put(key, loaded);
    }
    return Optional.ofNullable(loaded);
  }

  public void put(String key, String value) {
    store.write(key, value);
    cache.remove(key);
  }

  public int hitCount() {
    return hits.get();
  }

  public int missCount() {
    return misses.get();
  }
}
