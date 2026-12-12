package com.codivora.education.concurrencyvisibility;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class ConfigHolder {

  private static final AtomicInteger CONSTRUCTIONS = new AtomicInteger();

  private static volatile ConfigHolder instance;

  private final Map<String, String> settings;

  private ConfigHolder() {
    CONSTRUCTIONS.incrementAndGet();
    this.settings = Map.of("region", "hyderabad");
  }

  public static ConfigHolder getInstance() {
    if (instance == null) {
      synchronized (ConfigHolder.class) {
        if (instance == null) {
          instance = new ConfigHolder();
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
