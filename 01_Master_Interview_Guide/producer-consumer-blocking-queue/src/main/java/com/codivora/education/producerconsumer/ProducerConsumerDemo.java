package com.codivora.education.producerconsumer;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public final class ProducerConsumerDemo {

  private static final int QUEUE_CAPACITY = 5;
  private static final int ITEM_COUNT = 20;
  private static final int POISON_PILL = Integer.MIN_VALUE;

  private ProducerConsumerDemo() {}

  static Runnable producer(BlockingQueue<Integer> queue) {
    return () -> {
      try {
        for (int i = 1; i <= ITEM_COUNT; i++) {
          queue.put(i);
          System.out.println("produced -> " + i);
        }
        queue.put(POISON_PILL);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    };
  }

  static Runnable consumer(BlockingQueue<Integer> queue) {
    return () -> {
      try {
        int value;
        do {
          value = queue.take();
          if (value != POISON_PILL) {
            System.out.println("            consumed -> " + value);
          }
        } while (value != POISON_PILL);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    };
  }

  public static void main(String[] args) throws InterruptedException {
    BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
    System.out.println("bounded queue capacity -> " + QUEUE_CAPACITY);
    Thread producerThread = new Thread(producer(queue), "producer");
    Thread consumerThread = new Thread(consumer(queue), "consumer");
    producerThread.start();
    consumerThread.start();
    producerThread.join();
    consumerThread.join();
    System.out.println("both threads finished cleanly, queue size at end -> " + queue.size());
  }
}
