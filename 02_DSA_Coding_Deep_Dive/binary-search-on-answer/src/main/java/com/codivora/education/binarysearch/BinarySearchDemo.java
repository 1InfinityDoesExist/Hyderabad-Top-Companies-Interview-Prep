package com.codivora.education.binarysearch;

import java.util.Arrays;

public final class BinarySearchDemo {

  private BinarySearchDemo() {}

  public static void main(String[] args) {
    int[] piles = {3, 6, 7, 11};
    int h = 8;
    System.out.println("Piles: " + Arrays.toString(piles) + ", hours=" + h);
    System.out.println("Minimum eating speed: " + KokoEatingBananas.minEatingSpeed(piles, h));

    int[] weights = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
    System.out.println();
    System.out.println("Package weights: " + Arrays.toString(weights));
    for (int days : new int[] {5, 4, 1}) {
      System.out.println(
          "Least ship capacity for "
              + days
              + " days: "
              + ShipWithinDays.shipWithinDays(weights, days));
    }

    int[] rotated = {4, 5, 6, 7, 0, 1, 2};
    int target = 0;
    System.out.println();
    System.out.println("Rotated sorted array: " + Arrays.toString(rotated) + ", target=" + target);
    System.out.println("Index of target: " + SearchRotatedSortedArray.search(rotated, target));

    int missingTarget = 3;
    System.out.println(
        "Index of missing target "
            + missingTarget
            + ": "
            + SearchRotatedSortedArray.search(rotated, missingTarget));
  }
}
