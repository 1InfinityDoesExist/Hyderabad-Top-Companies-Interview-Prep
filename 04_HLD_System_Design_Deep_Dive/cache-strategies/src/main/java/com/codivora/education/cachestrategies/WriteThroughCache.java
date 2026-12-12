package com.codivora.education.cachestrategies;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class WriteThroughCache {

  private final Map<String, String> cache = new ConcurrentHashMap<>();
  private final BackingStore store;

  public WriteThroughCache(BackingStore store) {
    this.store = store;
  }

  public void put(String key, String value) {
    store.write(key, value);
    cache.put(key, value);
  }

  public Optional<String> get(String key) {
    return Optional.ofNullable(cache.computeIfAbsent(key, store::read));
  }

  public boolean isCached(String key) {
    return cache.containsKey(key);
  }
}
