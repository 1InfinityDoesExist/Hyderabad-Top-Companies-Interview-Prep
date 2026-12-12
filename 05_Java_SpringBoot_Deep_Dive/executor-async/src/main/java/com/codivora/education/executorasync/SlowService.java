package com.codivora.education.executorasync;

public final class SlowService {

  private SlowService() {}

  public static <T> T after(long millis, T value) {
    sleepQuietly(millis);
    return value;
  }

  public static <T> T failAfter(long millis, String message) {
    sleepQuietly(millis);
    throw new IllegalStateException(message);
  }

  public static void sleepQuietly(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("interrupted while simulating latency", interrupted);
    }
  }
}
