package com.codivora.education.deadlock;

public final class DeadlockDemo {

  private static final long RACE_WINDOW_MILLIS = 200;
  private static final long JOIN_TIMEOUT_MILLIS = 2_000;

  private DeadlockDemo() {}

  private static void acquireBothLocks(Object first, Object second, String label) {
    synchronized (first) {
      System.out.println(label + " acquired first lock");
      sleepQuietly(RACE_WINDOW_MILLIS);
      System.out.println(label + " attempting second lock");
      synchronized (second) {
        System.out.println(label + " acquired second lock");
      }
    }
    System.out.println(label + " released both locks, done");
  }

  private static void sleepQuietly(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  static void runDeadlockingScenario() throws InterruptedException {
    Object lockA = new Object();
    Object lockB = new Object();

    Thread threadOne =
        new Thread(() -> acquireBothLocks(lockA, lockB, "thread-1(A->B)"), "thread-1");
    Thread threadTwo =
        new Thread(() -> acquireBothLocks(lockB, lockA, "thread-2(B->A)"), "thread-2");
    threadOne.setDaemon(true);
    threadTwo.setDaemon(true);

    threadOne.start();
    threadTwo.start();

    threadOne.join(JOIN_TIMEOUT_MILLIS);
    threadTwo.join(JOIN_TIMEOUT_MILLIS);

    if (threadOne.isAlive() || threadTwo.isAlive()) {
      System.out.println("deadlock detected, timed out waiting for threads to finish");
    } else {
      System.out.println("both threads finished (no deadlock this run)");
    }
  }

  static void runFixedScenario() throws InterruptedException {
    Object lockA = new Object();
    Object lockB = new Object();

    Thread threadOne =
        new Thread(() -> acquireBothLocks(lockA, lockB, "fixed-thread-1(A->B)"), "fixed-thread-1");
    Thread threadTwo =
        new Thread(() -> acquireBothLocks(lockA, lockB, "fixed-thread-2(A->B)"), "fixed-thread-2");

    threadOne.start();
    threadTwo.start();

    threadOne.join(JOIN_TIMEOUT_MILLIS);
    threadTwo.join(JOIN_TIMEOUT_MILLIS);

    if (threadOne.isAlive() || threadTwo.isAlive()) {
      System.out.println("unexpected: fixed scenario did not finish in time");
    } else {
      System.out.println("both threads finished successfully, consistent lock ordering");
    }
  }

  public static void main(String[] args) throws InterruptedException {
    System.out.println("=== Scenario A: opposite lock acquisition order (reliably deadlocks) ===");
    runDeadlockingScenario();

    System.out.println();
    System.out.println("=== Scenario B: same global lock acquisition order (always completes) ===");
    runFixedScenario();
  }
}
