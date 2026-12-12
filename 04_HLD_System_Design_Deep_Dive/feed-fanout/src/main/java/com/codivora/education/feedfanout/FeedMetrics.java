package com.codivora.education.feedfanout;

import java.util.concurrent.atomic.AtomicLong;

public class FeedMetrics {

  private final AtomicLong postsPublished = new AtomicLong();
  private final AtomicLong feedWrites = new AtomicLong();
  private final AtomicLong feedReads = new AtomicLong();

  public void recordPublish() {
    postsPublished.incrementAndGet();
  }

  public void recordFeedWrite() {
    feedWrites.incrementAndGet();
  }

  public void recordFeedRead() {
    feedReads.incrementAndGet();
  }

  public long postsPublished() {
    return postsPublished.get();
  }

  public long feedWrites() {
    return feedWrites.get();
  }

  public long feedReads() {
    return feedReads.get();
  }

  public double writeAmplification() {
    long posts = postsPublished.get();
    return posts == 0 ? 0.0 : (double) feedWrites.get() / posts;
  }

  public void reset() {
    postsPublished.set(0);
    feedWrites.set(0);
    feedReads.set(0);
  }
}
