package com.codivora.education.feedfanout;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;

public class SlidingWindowCounter {

  private final Deque<long[]> buckets = new ArrayDeque<>();
  private final long windowMillis;

  public SlidingWindowCounter(Duration window) {
    this.windowMillis = window.toMillis();
  }

  public synchronized void increment(long nowMillis) {
    long bucketKey = nowMillis / 60_000;
    if (!buckets.isEmpty() && buckets.peekLast()[0] == bucketKey) {
      buckets.peekLast()[1]++;
    } else {
      buckets.addLast(new long[] {bucketKey, 1});
    }
    evictOlderThan(nowMillis);
  }

  public synchronized long count(long nowMillis) {
    evictOlderThan(nowMillis);
    return buckets.stream().mapToLong(bucket -> bucket[1]).sum();
  }

  public synchronized int retainedBuckets() {
    return buckets.size();
  }

  public Duration window() {
    return Duration.ofMillis(windowMillis);
  }

  private void evictOlderThan(long nowMillis) {
    long cutoffBucket = (nowMillis - windowMillis) / 60_000;
    while (!buckets.isEmpty() && buckets.peekFirst()[0] < cutoffBucket) {
      buckets.pollFirst();
    }
  }
}
