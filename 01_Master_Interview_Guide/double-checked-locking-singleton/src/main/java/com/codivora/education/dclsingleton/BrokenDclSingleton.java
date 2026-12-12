package com.codivora.education.dclsingleton;

public final class BrokenDclSingleton {

  private static BrokenDclSingleton instance;

  private final String configName;
  private final int connectionPoolSize;
  private final long initializedAtNanos;

  private BrokenDclSingleton() {
    this.configName = "primary-config";
    this.connectionPoolSize = 10;
    this.initializedAtNanos = System.nanoTime();
  }

  public static BrokenDclSingleton getInstance() {
    if (instance == null) {
      synchronized (BrokenDclSingleton.class) {
        if (instance == null) {
          instance = new BrokenDclSingleton();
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
