package com.codivora.education.producerconsumer;

import java.util.stream.Stream;

public final class ProducerConsumerDemo {

  private static final int CAPACITY = 5;
  private static final int PRODUCERS = 4;
  private static final int CONSUMERS = 3;
  private static final int ITEMS_PER_PRODUCER = 250;

  private ProducerConsumerDemo() {}

  public static void main(String[] args) throws InterruptedException {
    printSpuriousWakeupNote();
    WaitNotifyPipeline waitNotify =
        new WaitNotifyPipeline(CAPACITY, PRODUCERS, CONSUMERS, ITEMS_PER_PRODUCER);
    PipelineResult classic = waitNotify.run();
    printResult(classic);
    System.out.printf(
        "  producer waits=%d, consumer waits=%d, items left in buffer=%d%n",
        waitNotify.producerWaits(), waitNotify.consumerWaits(), waitNotify.remaining());
    System.out.println("  producers blocked whenever the buffer was full and consumers blocked");
    System.out.println("  whenever it was empty - that is backpressure, and it is why a fast");
    System.out.println("  producer cannot exhaust memory here.");
    System.out.println();

    BlockingQueuePipeline modern =
        new BlockingQueuePipeline(CAPACITY, PRODUCERS, CONSUMERS, ITEMS_PER_PRODUCER);
    PipelineResult blocking = modern.run();
    printResult(blocking);
    System.out.printf("  items left in queue=%d%n", modern.remaining());
    System.out.println("  identical semantics with no wait/notify in sight: ArrayBlockingQueue");
    System.out.println("  holds a ReentrantLock plus two Conditions (notFull, notEmpty) and does");
    System.out.println("  exactly what BoundedBuffer does, correctly, in library code.");
    System.out.println();
    printComparison(classic, blocking);
  }

  private static void printSpuriousWakeupNote() {
    System.out.println("=== Bounded buffer with synchronized / wait / notifyAll ===");
    System.out.printf(
        "  %d producers x %d items -> buffer(capacity %d) -> %d consumers%n",
        PRODUCERS, ITEMS_PER_PRODUCER, CAPACITY, CONSUMERS);
    System.out.println("  the condition is re-checked in a WHILE loop, never an if:");
    System.out.println("    while (items.size() == capacity) wait();");
    System.out.println("  wait() can return without any matching notify (a spurious wakeup), and");
    System.out.println("  notifyAll() wakes producers and consumers alike - a woken producer may");
    System.out.println("  still find the buffer full because another producer got there first.");
    System.out.println("  with an if, that producer would add to a full buffer and corrupt it.");
    System.out.println();
  }

  private static void printResult(PipelineResult result) {
    System.out.printf("--- %s ---%n", result.strategy());
    System.out.printf(
        "  produced=%d consumed=%d elapsed=%d ms%n",
        result.produced(), result.consumed(), result.elapsedMillis());
    System.out.printf(
        "  checksum=%d expected=%d -> nothing lost or duplicated: %s%n",
        result.checksum(), result.expectedChecksum(), result.lostNothing());
    System.out.printf(
        "  buffer high-water mark=%d of capacity %d%n",
        result.maxObservedSize(), result.capacity());
  }

  private static void printComparison(PipelineResult classic, PipelineResult blocking) {
    System.out.println("=== Side by side ===");
    System.out.printf("  %-28s %10s %10s %12s%n", "strategy", "produced", "consumed", "elapsed ms");
    Stream.of(classic, blocking)
        .forEach(
            result ->
                System.out.printf(
                    "  %-28s %10d %10d %12d%n",
                    result.strategy(),
                    result.produced(),
                    result.consumed(),
                    result.elapsedMillis()));
    System.out.println("  both drained completely and shut down cleanly through poison pills -");
    System.out.println("  one pill per consumer, injected only after every producer has joined.");
  }
}
