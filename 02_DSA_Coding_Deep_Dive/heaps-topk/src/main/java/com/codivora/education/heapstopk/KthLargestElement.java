package com.codivora.education.heapstopk;

import java.util.PriorityQueue;

public final class KthLargestElement {

  private KthLargestElement() {}

  public static int findKthLargest(int[] nums, int k) {
    PriorityQueue<Integer> heap = new PriorityQueue<>();
    for (int num : nums) {
      heap.add(num);
      if (heap.size() > k) heap.poll();
    }
    return heap.peek();
  }
}
