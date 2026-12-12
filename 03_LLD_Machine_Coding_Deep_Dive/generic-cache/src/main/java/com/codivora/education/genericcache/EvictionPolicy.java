package com.codivora.education.genericcache;

public interface EvictionPolicy<K> {

  void recordAccess(K key);

  void recordInsert(K key);

  K evictionCandidate();

  void remove(K key);
}
