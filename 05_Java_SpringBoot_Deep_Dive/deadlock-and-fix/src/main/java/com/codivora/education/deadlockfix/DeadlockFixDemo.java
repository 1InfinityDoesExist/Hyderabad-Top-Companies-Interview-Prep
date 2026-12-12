package com.codivora.education.deadlockfix;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.Arrays;

public final class DeadlockFixDemo {

  private DeadlockFixDemo() {}

  public static void main(String[] args) throws InterruptedException {
    printDeadlock();
    printOrderedTransfer();
    printTryLockTransfer();
    printSummary();
  }

  private static void printDeadlock() throws InterruptedException {
    System.out.println("=== 1. Two locks, two threads, opposite order ===");
    System.out.println("  thread one takes lockA then lockB; thread two takes lockB then lockA.");
    System.out.println("  the 50 ms sleep between acquisitions makes the interleaving certain.");
    DeadlockDemo demo = new DeadlockDemo();
    boolean stuck = demo.deadlockingTransfer();
    System.out.printf("  deadlocked? %s%n", stuck);
    reportJvmDetectedDeadlocks();
    System.out.println("  join(1000) is what keeps this demo runnable - without a timeout the");
    System.out.println("  main thread would wait forever. The two workers are daemon threads,");
    System.out.println("  so they stay blocked but never stop the JVM from exiting.");
    System.out.println();
  }

  private static void printOrderedTransfer() {
    System.out.println("=== 2. Fix one: global lock ordering ===");
    DeadlockDemo demo = new DeadlockDemo();
    System.out.printf(
        "  identityHashCode(lockA)=%d identityHashCode(lockB)=%d%n",
        System.identityHashCode(demo.lockA()), System.identityHashCode(demo.lockB()));
    System.out.println("  caller asks for (lockA, lockB):");
    demo.orderedTransfer(demo.lockA(), demo.lockB());
    System.out.println("  caller asks for (lockB, lockA):");
    demo.orderedTransfer(demo.lockB(), demo.lockA());
    System.out.println("  both callers acquire in the SAME order because the order comes from");
    System.out.println("  the locks, not the caller. No cycle can form, so no deadlock is");
    System.out.println("  possible - this is the strongest fix when you control every call site.");
    System.out.println("  in real code order by a stable business key (account id), because");
    System.out.println("  identity hash codes are not stable across JVM runs.");
    System.out.println();
  }

  private static void printTryLockTransfer() throws InterruptedException {
    System.out.println("=== 3. Fix two: ReentrantLock.tryLock with a timeout ===");
    System.out.println("  same opposite-order acquisition, but a thread that cannot get the");
    System.out.println("  second lock in 150 ms releases the first and retries.");
    DeadlockDemo demo = new DeadlockDemo();
    TransferOutcome outcome = demo.tryLockTransfer(150);
    System.out.printf(
        "  completed=%d  abandoned attempts=%d  still stuck=%s%n",
        outcome.completed(), outcome.abandonedAttempts(), outcome.stillStuck());
    System.out.println("  the cycle still forms; it just cannot persist, because holding a lock");
    System.out.println("  is now time-bounded. The cost is that work can fail and must be");
    System.out.println("  retried - use this when you cannot impose a global order.");
    System.out.println();
  }

  private static void printSummary() {
    System.out.println("=== 4. Summary ===");
    System.out.println("  deadlock needs all four: mutual exclusion, hold-and-wait, no");
    System.out.println("  preemption, circular wait. Ordered locking removes circular wait.");
    System.out.println("  tryLock with a timeout removes no-preemption. Removing any one is");
    System.out.println("  enough.");
  }

  private static void reportJvmDetectedDeadlocks() {
    ThreadMXBean threads = ManagementFactory.getThreadMXBean();
    long[] deadlocked = threads.findDeadlockedThreads();
    if (deadlocked == null) {
      System.out.println("  ThreadMXBean.findDeadlockedThreads(): none reported");
      return;
    }
    System.out.printf(
        "  ThreadMXBean.findDeadlockedThreads(): %s -> %s%n",
        Arrays.toString(deadlocked),
        Arrays.stream(threads.getThreadInfo(deadlocked))
            .map(info -> info.getThreadName() + " blocked on " + info.getLockName())
            .toList());
  }
}
