package com.codivora.education.resilience;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.LongConsumer;
import java.util.function.Supplier;

public final class RetryPolicy {

  private RetryPolicy() {}

  public static <T> T retryWithBackoff(Supplier<T> action, int maxAttempts, long baseDelayMillis) {
    return retryWithBackoff(action, maxAttempts, baseDelayMillis, delay -> {});
  }

  public static <T> T retryWithBackoff(
      Supplier<T> action, int maxAttempts, long baseDelayMillis, LongConsumer delayRecorder) {
    RuntimeException last = null;
    for (int attempt = 0; attempt < maxAttempts; attempt++) {
      try {
        return action.get();
      } catch (RuntimeException failure) {
        last = failure;
        long backoff = baseDelayMillis * (1L << attempt);
        long jitter = ThreadLocalRandom.current().nextLong(backoff / 2 + 1);
        long delay = backoff / 2 + jitter;
        delayRecorder.accept(delay);
        try {
          Thread.sleep(delay);
        } catch (InterruptedException interrupted) {
          Thread.currentThread().interrupt();
          throw failure;
        }
      }
    }
    throw last;
  }

  public static long minimumDelayFor(int attempt, long baseDelayMillis) {
    return baseDelayMillis * (1L << attempt) / 2;
  }

  public static long maximumDelayFor(int attempt, long baseDelayMillis) {
    return baseDelayMillis * (1L << attempt);
  }
}
