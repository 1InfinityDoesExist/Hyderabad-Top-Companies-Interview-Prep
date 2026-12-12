package com.codivora.education.genericcache;

import java.util.LinkedHashSet;

public final class LruPolicy<K> implements EvictionPolicy<K> {

  private final LinkedHashSet<K> order = new LinkedHashSet<>();

  @Override
  public synchronized void recordAccess(K key) {
    order.remove(key);
    order.add(key);
  }

  @Override
  public synchronized void recordInsert(K key) {
    order.add(key);
  }

  @Override
  public synchronized K evictionCandidate() {
    return order.iterator().next();
  }

  @Override
  public synchronized void remove(K key) {
    order.remove(key);
  }

  @Override
  public synchronized String toString() {
    return order.toString();
  }
}
