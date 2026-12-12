package com.codivora.education.dclsingleton;

public final class CorrectDclSingleton {

  private static volatile CorrectDclSingleton instance;

  private final String configName;
  private final int connectionPoolSize;
  private final long initializedAtNanos;

  private CorrectDclSingleton() {
    this.configName = "primary-config";
    this.connectionPoolSize = 10;
    this.initializedAtNanos = System.nanoTime();
  }

  public static CorrectDclSingleton getInstance() {
    if (instance == null) {
      synchronized (CorrectDclSingleton.class) {
        if (instance == null) {
          instance = new CorrectDclSingleton();
        }
      }
    }
    return instance;
  }

  public String getConfigName() {
    return configName;
  }

  public int getConnectionPoolSize() {
    return connectionPoolSize;
  }

  public long getInitializedAtNanos() {
    return initializedAtNanos;
  }
}
