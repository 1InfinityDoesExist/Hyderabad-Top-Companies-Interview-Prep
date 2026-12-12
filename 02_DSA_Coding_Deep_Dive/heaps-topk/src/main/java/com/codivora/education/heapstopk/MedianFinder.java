package com.codivora.education.heapstopk;

import java.util.Collections;
import java.util.PriorityQueue;

public final class MedianFinder {

  private final PriorityQueue<Integer> lowerHalf = new PriorityQueue<>(Collections.reverseOrder());
  private final PriorityQueue<Integer> upperHalf = new PriorityQueue<>();

  public void addNum(int num) {
    if (lowerHalf.isEmpty() || num <= lowerHalf.peek()) {
      lowerHalf.add(num);
    } else {
      upperHalf.add(num);
    }
    if (lowerHalf.size() > upperHalf.size() + 1) {
      upperHalf.add(lowerHalf.poll());
    } else if (upperHalf.size() > lowerHalf.size() + 1) {
      lowerHalf.add(upperHalf.poll());
    }
  }

  public double findMedian() {
    if (lowerHalf.size() == upperHalf.size()) {
      return (lowerHalf.peek() + upperHalf.peek()) / 2.0;
    }
    return lowerHalf.size() > upperHalf.size() ? lowerHalf.peek() : upperHalf.peek();
  }
}
