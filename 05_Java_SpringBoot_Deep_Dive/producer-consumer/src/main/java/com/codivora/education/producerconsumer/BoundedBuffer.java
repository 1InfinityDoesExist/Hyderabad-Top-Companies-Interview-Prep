package com.codivora.education.producerconsumer;

import java.util.ArrayDeque;
import java.util.Queue;

public class BoundedBuffer<T> {

  private final Queue<T> items = new ArrayDeque<>();
  private final int capacity;
  private int maxObservedSize;
  private int producerWaits;
  private int consumerWaits;

  public BoundedBuffer(int capacity) {
    if (capacity <= 0) {
      throw new IllegalArgumentException("capacity must be positive");
    }
    this.capacity = capacity;
  }

  public synchronized void put(T item) throws InterruptedException {
    while (items.size() == capacity) {
      producerWaits++;
      wait();
    }
    items.add(item);
    maxObservedSize = Math.max(maxObservedSize, items.size());
    notifyAll();
  }

  public synchronized T take() throws InterruptedException {
    while (items.isEmpty()) {
      consumerWaits++;
      wait();
    }
    T item = items.poll();
    notifyAll();
    return item;
  }

  public synchronized int size() {
    return items.size();
  }

  public int capacity() {
    return capacity;
  }

  public synchronized int maxObservedSize() {
    return maxObservedSize;
  }

  public synchronized int producerWaits() {
    return producerWaits;
  }

  public synchronized int consumerWaits() {
    return consumerWaits;
  }
}
