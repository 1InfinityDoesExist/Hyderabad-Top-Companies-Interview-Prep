package com.codivora.education.producerconsumer;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;

public class WaitNotifyPipeline {

  private final BoundedBuffer<WorkItem> buffer;
  private final int producerCount;
  private final int consumerCount;
  private final int itemsPerProducer;
  private final AtomicInteger produced = new AtomicInteger();
  private final AtomicInteger consumed = new AtomicInteger();
  private final AtomicLong checksum = new AtomicLong();

  public WaitNotifyPipeline(
      int capacity, int producerCount, int consumerCount, int itemsPerProducer) {
    this.buffer = new BoundedBuffer<>(capacity);
    this.producerCount = producerCount;
    this.consumerCount = consumerCount;
    this.itemsPerProducer = itemsPerProducer;
  }

  public PipelineResult run() throws InterruptedException {
    long startedAt = System.currentTimeMillis();
    List<Thread> producers =
        IntStream.range(0, producerCount)
            .mapToObj(index -> new Thread(producerTask(index), "producer-" + index))
            .toList();
    List<Thread> consumers =
        IntStream.range(0, consumerCount)
            .mapToObj(index -> new Thread(consumerTask(), "consumer-" + index))
            .toList();

    consumers.forEach(Thread::start);
    producers.forEach(Thread::start);
    for (Thread producer : producers) {
      producer.join();
    }
    for (int pill = 0; pill < consumerCount; pill++) {
      buffer.put(WorkItem.poison());
    }
    for (Thread consumer : consumers) {
      consumer.join();
    }

    int total = producerCount * itemsPerProducer;
    return new PipelineResult(
        "synchronized/wait/notifyAll",
        produced.get(),
        consumed.get(),
        checksum.get(),
        (long) total * (total - 1) / 2,
        buffer.maxObservedSize(),
        buffer.capacity(),
        System.currentTimeMillis() - startedAt);
  }

  public int producerWaits() {
    return buffer.producerWaits();
  }

  public int consumerWaits() {
    return buffer.consumerWaits();
  }

  public int remaining() {
    return buffer.size();
  }

  private Runnable producerTask(int producerIndex) {
    return () -> {
      try {
        for (int i = 0; i < itemsPerProducer; i++) {
          buffer.put(WorkItem.of(producerIndex * itemsPerProducer + i));
          produced.incrementAndGet();
        }
      } catch (InterruptedException interrupted) {
        Thread.currentThread().interrupt();
      }
    };
  }

  private Runnable consumerTask() {
    return () -> {
      try {
        while (true) {
          WorkItem item = buffer.take();
          if (item.poisonPill()) {
            return;
          }
          consumed.incrementAndGet();
          checksum.addAndGet(item.id());
        }
      } catch (InterruptedException interrupted) {
        Thread.currentThread().interrupt();
      }
    };
  }
}
