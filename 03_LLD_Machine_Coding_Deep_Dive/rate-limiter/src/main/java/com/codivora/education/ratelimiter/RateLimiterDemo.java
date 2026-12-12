package com.codivora.education.ratelimiter;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public final class RateLimiterDemo {

  private RateLimiterDemo() {}

  public static void main(String[] args) throws InterruptedException {
    System.out.println("=== Burst against a 3-token bucket ===");
    TokenBucketRateLimiter limiter = new TokenBucketRateLimiter(3, 60_000L);
    IntStream.rangeClosed(1, 5).forEach(i -> fire(limiter, "api-key-alpha", "request " + i));
    System.out.println(
        "tokens left for api-key-alpha: " + limiter.remainingTokens("api-key-alpha"));

    System.out.println();
    System.out.println("=== A different client key has its own bucket ===");
    IntStream.rangeClosed(1, 3).forEach(i -> fire(limiter, "api-key-beta", "request " + i));
    System.out.println(
        "tokens left for api-key-alpha: " + limiter.remainingTokens("api-key-alpha"));
    System.out.println("tokens left for api-key-beta : " + limiter.remainingTokens("api-key-beta"));
    System.out.println("buckets tracked: " + limiter.trackedClients());

    System.out.println();
    System.out.println("=== Refill restores the allowance ===");
    TokenBucketRateLimiter refilling = new TokenBucketRateLimiter(2, 300L);
    fire(refilling, "poller", "before window 1");
    fire(refilling, "poller", "before window 2");
    fire(refilling, "poller", "before window 3");
    Thread.sleep(350L);
    System.out.println("... 350ms later, the refill interval elapsed ...");
    fire(refilling, "poller", "after window 1");
    fire(refilling, "poller", "after window 2");
    fire(refilling, "poller", "after window 3");

    System.out.println();
    System.out.println("=== 20 threads, one 5-token bucket ===");
    concurrentBurst();
  }

  private static void fire(TokenBucketRateLimiter limiter, String clientKey, String label) {
    boolean allowed = limiter.tryAcquire(clientKey);
    System.out.println(
        "  " + clientKey + " " + label + " -> " + (allowed ? "ALLOWED" : "REJECTED (429)"));
  }

  private static void concurrentBurst() throws InterruptedException {
    TokenBucketRateLimiter limiter = new TokenBucketRateLimiter(5, 60_000L);
    CountDownLatch start = new CountDownLatch(1);
    CountDownLatch done = new CountDownLatch(20);
    AtomicInteger allowed = new AtomicInteger();
    AtomicInteger rejected = new AtomicInteger();

    IntStream.rangeClosed(1, 20)
        .forEach(
            i ->
                new Thread(
                        () -> {
                          try {
                            start.await();
                            if (limiter.tryAcquire("stress")) {
                              allowed.incrementAndGet();
                            } else {
                              rejected.incrementAndGet();
                            }
                          } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                          } finally {
                            done.countDown();
                          }
                        },
                        "burst-" + i)
                    .start());

    start.countDown();
    done.await();
    System.out.println("  allowed  = " + allowed.get());
    System.out.println("  rejected = " + rejected.get());
    System.out.println("  never oversold = " + (allowed.get() == 5));
    System.out.println("  tokens left = " + limiter.remainingTokens("stress"));
  }
}
