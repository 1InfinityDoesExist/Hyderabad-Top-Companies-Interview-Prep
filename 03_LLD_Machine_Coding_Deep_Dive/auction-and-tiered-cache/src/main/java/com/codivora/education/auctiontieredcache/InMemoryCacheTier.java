package com.codivora.education.auctiontieredcache;

import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class InMemoryCacheTier implements CacheTier {

  private final String name;
  private final Map<String, String> store = new ConcurrentHashMap<>();
  private final AtomicInteger hits = new AtomicInteger();
  private final AtomicInteger misses = new AtomicInteger();

  public InMemoryCacheTier(String name) {
    this.name = name;
  }

  @Override
  public Optional<String> get(String key) {
    String value = store.get(key);
    if (value == null) {
      misses.incrementAndGet();
    } else {
      hits.incrementAndGet();
    }
    return Optional.ofNullable(value);
  }

  @Override
  public void put(String key, String value) {
    store.put(key, value);
  }

  public String name() {
    return name;
  }

  public Map<String, String> snapshot() {
    return new TreeMap<>(store);
  }

  public String stats() {
    return name + " hits=" + hits.get() + " misses=" + misses.get() + " keys=" + snapshot();
  }
}
