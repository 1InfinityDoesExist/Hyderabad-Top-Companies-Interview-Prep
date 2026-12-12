package com.codivora.education.collectionsinternals;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConcurrentCounters {

  private final ConcurrentHashMap<String, Integer> counts = new ConcurrentHashMap<>();

  public void incrementWrong(String key) {
    Integer current = counts.get(key);
    counts.put(key, current == null ? 1 : current + 1);
  }

  public void incrementCorrect(String key) {
    counts.merge(key, 1, Integer::sum);
  }

  public Map<String, Integer> snapshot() {
    return Map.copyOf(counts);
  }

  public int countOf(String key) {
    return counts.getOrDefault(key, 0);
  }
}
