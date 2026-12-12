package com.codivora.education.heapstopk;

import java.util.Arrays;

public final class HeapsTopKDemo {

  private HeapsTopKDemo() {}

  public static void main(String[] args) {
    MedianFinder medianFinder = new MedianFinder();
    int[] stream = {5, 15, 1, 3};
    System.out.println("MedianFinder stream: " + Arrays.toString(stream));
    for (int num : stream) {
      medianFinder.addNum(num);
      System.out.println("  after adding " + num + ", median = " + medianFinder.findMedian());
    }

    int[] kthInput = {3, 2, 3, 1, 2, 4, 5, 5, 6};
    System.out.println();
    System.out.println("KthLargestElement input: " + Arrays.toString(kthInput));
    for (int k : new int[] {1, 4, 9}) {
      System.out.println("  k=" + k + " -> " + KthLargestElement.findKthLargest(kthInput, k));
    }

    int[] citations = {3, 0, 6, 1, 5};
    System.out.println();
    System.out.println("Citations: " + Arrays.toString(citations));
    System.out.println("H-Index: " + HIndex.hIndex(citations));
  }
}
