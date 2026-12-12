package com.codivora.education.producerconsumer;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;

public class BlockingQueuePipeline {

  private final BlockingQueue<WorkItem> queue;
  private final int capacity;
  private final int producerCount;
  private final int consumerCount;
  private final int itemsPerProducer;
  private final AtomicInteger produced = new AtomicInteger();
  private final AtomicInteger consumed = new AtomicInteger();
  private final AtomicInteger maxObservedSize = new AtomicInteger();
  private final AtomicLong checksum = new AtomicLong();

  public BlockingQueuePipeline(
      int capacity, int producerCount, int consumerCount, int itemsPerProducer) {
    this.queue = new ArrayBlockingQueue<>(capacity);
    this.capacity = capacity;
    this.producerCount = producerCount;
    this.consumerCount = consumerCount;
    this.itemsPerProducer = itemsPerProducer;
  }

  public PipelineResult run() throws InterruptedException {
    long startedAt = System.currentTimeMillis();
    ExecutorService pool = Executors.newFixedThreadPool(producerCount + consumerCount);
    CountDownLatch producersDone = new CountDownLatch(producerCount);
    CountDownLatch consumersDone = new CountDownLatch(consumerCount);

    IntStream.range(0, consumerCount)
        .forEach(
            index ->
                pool.execute(
                    () -> {
                      try {
                        while (true) {
                          WorkItem item = queue.take();
                          if (item.poisonPill()) {
                            return;
                          }
                          consumed.incrementAndGet();
                          checksum.addAndGet(item.id());
                        }
                      } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                      } finally {
                        consumersDone.countDown();
                      }
                    }));

    IntStream.range(0, producerCount)
        .forEach(
            index ->
                pool.execute(
                    () -> {
                      try {
                        for (int i = 0; i < itemsPerProducer; i++) {
                          queue.put(WorkItem.of(index * itemsPerProducer + i));
                          produced.incrementAndGet();
                          maxObservedSize.accumulateAndGet(queue.size(), Math::max);
                        }
                      } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                      } finally {
                        producersDone.countDown();
                      }
                    }));

    producersDone.await();
    for (int pill = 0; pill < consumerCount; pill++) {
      queue.put(WorkItem.poison());
    }
    consumersDone.await();
    pool.shutdown();
    pool.awaitTermination(5, TimeUnit.SECONDS);

    int total = producerCount * itemsPerProducer;
    return new PipelineResult(
        "ArrayBlockingQueue",
        produced.get(),
        consumed.get(),
        checksum.get(),
        (long) total * (total - 1) / 2,
        maxObservedSize.get(),
        capacity,
        System.currentTimeMillis() - startedAt);
  }

  public int remaining() {
    return queue.size();
  }
}
