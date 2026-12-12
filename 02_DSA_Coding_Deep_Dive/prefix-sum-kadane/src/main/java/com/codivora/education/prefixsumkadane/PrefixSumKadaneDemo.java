package com.codivora.education.prefixsumkadane;

import java.util.Arrays;

public final class PrefixSumKadaneDemo {

  private PrefixSumKadaneDemo() {}

  public static void main(String[] args) {
    int[] nums = {-2, 1, -3, 4, -1, 2, 1, -5, 4};
    System.out.println("Input array: " + Arrays.toString(nums));
    System.out.println("Kadane max subarray sum: " + MaxSubArray.maxSubArray(nums));

    int[] divInput = {4, 5, 0, -2, -3, 1};
    int k = 5;
    System.out.println();
    System.out.println("Input array: " + Arrays.toString(divInput) + ", k=" + k);
    System.out.println(
        "Subarrays with sum divisible by k: " + SubarraysDivByK.subarraysDivByK(divInput, k));
  }
}
