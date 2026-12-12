package com.codivora.education.concurrencyvisibility;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public class VisibilityDemo {

  private volatile int volatileCounter = 0;
  private final AtomicInteger atomicCounter = new AtomicInteger();
  private int guardedCounter = 0;

  public void runAll(int threads, int incrementsEach) throws InterruptedException {
    ExecutorService pool = Executors.newFixedThreadPool(threads);
    CountDownLatch ready = new CountDownLatch(threads);
    CountDownLatch start = new CountDownLatch(1);
    CountDownLatch done = new CountDownLatch(threads);
    IntStream.range(0, threads)
        .forEach(
            thread ->
                pool.submit(
                    () -> {
                      ready.countDown();
                      awaitQuietly(start);
                      IntStream.range(0, incrementsEach)
                          .forEach(
                              index -> {
                                volatileCounter++;
                                atomicCounter.incrementAndGet();
                                synchronized (this) {
                                  guardedCounter++;
                                }
                              });
                      done.countDown();
                    }));
    ready.await();
    start.countDown();
    done.await();
    pool.shutdown();

    int expected = threads * incrementsEach;
    System.out.printf("  expected      : %,d%n", expected);
    System.out.printf(
        "  volatile      : %,d   <- WRONG, ++ is read-modify-write (lost %,d)%n",
        volatileCounter, expected - volatileCounter);
    System.out.printf("  atomic        : %,d%n", atomicCounter.get());
    System.out.printf("  synchronized  : %,d%n", guardedCounter);
  }

  public int volatileCounter() {
    return volatileCounter;
  }

  public int atomicCounter() {
    return atomicCounter.get();
  }

  public synchronized int guardedCounter() {
    return guardedCounter;
  }

  private static void awaitQuietly(CountDownLatch latch) {
    try {
      latch.await();
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
    }
  }
}
