package com.codivora.education.twopointers;

import java.util.Arrays;

public final class TwoPointersDemo {

  private TwoPointersDemo() {}

  public static void main(String[] args) {
    int[] threeSumInput = {-1, 0, 1, 2, -1, -4};
    System.out.println("ThreeSum input: " + Arrays.toString(threeSumInput));
    System.out.println("ThreeSum triplets: " + ThreeSum.threeSum(threeSumInput));

    int[] heights = {0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1};
    System.out.println();
    System.out.println("TrappingRainWater heights: " + Arrays.toString(heights));
    System.out.println("Trapped water units: " + TrappingRainWater.trap(heights));

    int[] twoSumInput = {2, 7, 11, 15};
    int target = 9;
    System.out.println();
    System.out.println("TwoSum input: " + Arrays.toString(twoSumInput) + ", target=" + target);
    System.out.println("TwoSum indices: " + Arrays.toString(TwoSum.twoSum(twoSumInput, target)));

    int[] unsorted = {2, 6, 4, 8, 10, 9, 15};
    int[] alreadySorted = {1, 2, 3, 4};
    System.out.println();
    System.out.println("SmallestSubarrayToSort input: " + Arrays.toString(unsorted));
    System.out.println(
        "Shortest window to sort: " + SmallestSubarrayToSort.findUnsortedSubarray(unsorted));
    System.out.println("SmallestSubarrayToSort input: " + Arrays.toString(alreadySorted));
    System.out.println(
        "Shortest window to sort: " + SmallestSubarrayToSort.findUnsortedSubarray(alreadySorted));

    int[] oddA = {1, 3};
    int[] oddB = {2};
    int[] evenA = {1, 2};
    int[] evenB = {3, 4};
    System.out.println();
    System.out.println(
        "MedianOfTwoSortedArrays "
            + Arrays.toString(oddA)
            + " + "
            + Arrays.toString(oddB)
            + " = "
            + MedianOfTwoSortedArrays.findMedianSortedArrays(oddA, oddB));
    System.out.println(
        "MedianOfTwoSortedArrays "
            + Arrays.toString(evenA)
            + " + "
            + Arrays.toString(evenB)
            + " = "
            + MedianOfTwoSortedArrays.findMedianSortedArrays(evenA, evenB));
  }
}
