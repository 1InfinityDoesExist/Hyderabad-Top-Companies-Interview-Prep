package com.codivora.education.concurrencyvisibility;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class BrokenConfigHolder {

  private static final AtomicInteger CONSTRUCTIONS = new AtomicInteger();

  private static BrokenConfigHolder instance;

  private final Map<String, String> settings;

  private BrokenConfigHolder() {
    CONSTRUCTIONS.incrementAndGet();
    this.settings = Map.of("region", "hyderabad");
  }

  public static BrokenConfigHolder getInstance() {
    if (instance == null) {
      synchronized (BrokenConfigHolder.class) {
        if (instance == null) {
          instance = new BrokenConfigHolder();
        }
      }
    }
    return instance;
  }

  public Map<String, String> settings() {
    return settings;
  }

  public static int constructions() {
    return CONSTRUCTIONS.get();
  }
}
