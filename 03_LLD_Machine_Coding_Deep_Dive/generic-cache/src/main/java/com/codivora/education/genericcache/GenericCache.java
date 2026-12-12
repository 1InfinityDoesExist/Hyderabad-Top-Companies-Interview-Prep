package com.codivora.education.genericcache;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class GenericCache<K, V> {

  private final int capacity;
  private final Map<K, V> store = new ConcurrentHashMap<>();
  private final EvictionPolicy<K> policy;

  public GenericCache(int capacity, EvictionPolicy<K> policy) {
    this.capacity = capacity;
    this.policy = policy;
  }

  public synchronized Optional<V> get(K key) {
    V value = store.get(key);
    if (value != null) {
      policy.recordAccess(key);
    }
    return Optional.ofNullable(value);
  }

  public synchronized void put(K key, V value) {
    if (!store.containsKey(key) && store.size() >= capacity) {
      K evict = policy.evictionCandidate();
      store.remove(evict);
      policy.remove(evict);
    }
    store.put(key, value);
    policy.recordInsert(key);
  }

  public synchronized boolean containsKey(K key) {
    return store.containsKey(key);
  }

  public synchronized int size() {
    return store.size();
  }
}
