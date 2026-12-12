package com.codivora.education.deadlockfix;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class DeadlockDemo {

  private static final int MAX_TRY_LOCK_ATTEMPTS = 4;

  private final Object lockA = new Object();
  private final Object lockB = new Object();
  private final ReentrantLock lockOne = new ReentrantLock();
  private final ReentrantLock lockTwo = new ReentrantLock();

  public Object lockA() {
    return lockA;
  }

  public Object lockB() {
    return lockB;
  }

  public boolean deadlockingTransfer() throws InterruptedException {
    Thread one =
        new Thread(
            () -> {
              synchronized (lockA) {
                System.out.println("    thread one holds lockA, wants lockB");
                sleepQuietly(50);
                synchronized (lockB) {
                  System.out.println("    thread one done");
                }
              }
            });
    Thread two =
        new Thread(
            () -> {
              synchronized (lockB) {
                System.out.println("    thread two holds lockB, wants lockA");
                sleepQuietly(50);
                synchronized (lockA) {
                  System.out.println("    thread two done");
                }
              }
            });
    one.setDaemon(true);
    two.setDaemon(true);
    one.start();
    two.start();
    one.join(1000);
    two.join(1000);
    boolean stuck = one.isAlive() || two.isAlive();
    if (stuck) {
      System.out.println("    DEADLOCK detected (timed out)");
    }
    return stuck;
  }

  public void orderedTransfer(Object first, Object second) {
    Object primary =
        System.identityHashCode(first) < System.identityHashCode(second) ? first : second;
    Object secondary = primary == first ? second : first;
    synchronized (primary) {
      synchronized (secondary) {
        System.out.println("    completed under global lock ordering");
      }
    }
  }

  public TransferOutcome tryLockTransfer(long lockTimeoutMillis) throws InterruptedException {
    AtomicInteger completed = new AtomicInteger();
    AtomicInteger abandonedAttempts = new AtomicInteger();
    Thread one =
        new Thread(
            () ->
                runWithTryLock(
                    "thread one",
                    lockOne,
                    lockTwo,
                    lockTimeoutMillis,
                    completed,
                    abandonedAttempts));
    Thread two =
        new Thread(
            () ->
                runWithTryLock(
                    "thread two",
                    lockTwo,
                    lockOne,
                    lockTimeoutMillis,
                    completed,
                    abandonedAttempts));
    one.setDaemon(true);
    two.setDaemon(true);
    one.start();
    two.start();
    one.join(5000);
    two.join(5000);
    return new TransferOutcome(
        completed.get(), abandonedAttempts.get(), one.isAlive() || two.isAlive());
  }

  private void runWithTryLock(
      String name,
      ReentrantLock first,
      ReentrantLock second,
      long lockTimeoutMillis,
      AtomicInteger completed,
      AtomicInteger abandonedAttempts) {
    for (int attempt = 1; attempt <= MAX_TRY_LOCK_ATTEMPTS; attempt++) {
      if (attemptTransfer(name, first, second, lockTimeoutMillis, attempt, abandonedAttempts)) {
        completed.incrementAndGet();
        return;
      }
      sleepQuietly(ThreadLocalRandom.current().nextLong(20, 80));
    }
    System.out.println("    " + name + " gave up after " + MAX_TRY_LOCK_ATTEMPTS + " attempts");
  }

  private boolean attemptTransfer(
      String name,
      ReentrantLock first,
      ReentrantLock second,
      long lockTimeoutMillis,
      int attempt,
      AtomicInteger abandonedAttempts) {
    try {
      if (!first.tryLock(lockTimeoutMillis, TimeUnit.MILLISECONDS)) {
        abandonedAttempts.incrementAndGet();
        return false;
      }
      try {
        sleepQuietly(50);
        if (!second.tryLock(lockTimeoutMillis, TimeUnit.MILLISECONDS)) {
          abandonedAttempts.incrementAndGet();
          System.out.printf(
              "    %s attempt %d: second lock timed out, releasing the first%n", name, attempt);
          return false;
        }
        try {
          System.out.printf("    %s completed on attempt %d%n", name, attempt);
          return true;
        } finally {
          second.unlock();
        }
      } finally {
        first.unlock();
      }
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
      return false;
    }
  }

  static void sleepQuietly(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
    }
  }
}
