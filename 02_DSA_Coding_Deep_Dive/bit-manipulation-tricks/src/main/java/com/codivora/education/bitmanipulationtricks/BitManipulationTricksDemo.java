package com.codivora.education.bitmanipulationtricks;

import java.util.Arrays;

public final class BitManipulationTricksDemo {

  private BitManipulationTricksDemo() {}

  public static void main(String[] args) {
    int[] xorInput = {4, 1, 2, 1, 2};
    System.out.println("XorTrick input: " + Arrays.toString(xorInput));
    System.out.println("Single number: " + XorTrick.singleNumber(xorInput));

    int[] majorityInput = {2, 2, 1, 1, 1, 2, 2};
    System.out.println();
    System.out.println("BoyerMooreVoting input: " + Arrays.toString(majorityInput));
    System.out.println("Majority element: " + BoyerMooreVoting.majorityElement(majorityInput));

    int[] cyclicInput = {4, 3, 2, 7, 8, 2, 3, 1};
    System.out.println();
    System.out.println("CyclicSort input: " + Arrays.toString(cyclicInput));
    System.out.println("Disappeared numbers: " + CyclicSort.findDisappearedNumbers(cyclicInput));

    int[] colors = {2, 0, 2, 1, 1, 0};
    System.out.println();
    System.out.println("DutchNationalFlag before: " + Arrays.toString(colors));
    DutchNationalFlag.sortColors(colors);
    System.out.println("DutchNationalFlag after:  " + Arrays.toString(colors));

    int[] temps = {73, 74, 75, 71, 69, 72, 76, 73};
    System.out.println();
    System.out.println("MonotonicStack temperatures: " + Arrays.toString(temps));
    System.out.println(
        "Days until warmer: " + Arrays.toString(MonotonicStack.dailyTemperatures(temps)));

    int[] bars = {2, 1, 5, 6, 2, 3};
    System.out.println();
    System.out.println("LargestRectangleHistogram bars: " + Arrays.toString(bars));
    System.out.println(
        "Largest rectangle area: " + LargestRectangleHistogram.largestRectangleArea(bars));

    System.out.println();
    System.out.println("BitTricks hammingWeight(11) = " + BitTricks.hammingWeight(11));
    System.out.println("BitTricks hammingWeight(128) = " + BitTricks.hammingWeight(128));
    System.out.println("BitTricks isPowerOfTwo(16) = " + BitTricks.isPowerOfTwo(16));
    System.out.println("BitTricks isPowerOfTwo(18) = " + BitTricks.isPowerOfTwo(18));
    System.out.println("BitTricks power(2, 10, 1000) = " + BitTricks.power(2, 10, 1000));
    System.out.println(
        "BitTricks power(3, 200, 1000000007) = " + BitTricks.power(3, 200, 1_000_000_007L));

    int[] subsetItems = {3, 34, 4, 12, 5, 2};
    System.out.println();
    System.out.println("MeetInTheMiddle items: " + Arrays.toString(subsetItems));
    for (int limit : new int[] {20, 60, 1}) {
      System.out.println(
          "  best subset sum <= "
              + limit
              + ": "
              + MeetInTheMiddle.maxSubsetSumUnder(subsetItems, limit));
    }
  }
}
