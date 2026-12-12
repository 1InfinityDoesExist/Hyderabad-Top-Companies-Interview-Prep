package com.codivora.education.prefixsumkadane;

public final class MaxSubArray {

  private MaxSubArray() {}

  public static int maxSubArray(int[] nums) {
    int currentSum = nums[0], bestSum = nums[0];
    for (int i = 1; i < nums.length; i++) {
      currentSum = Math.max(nums[i], currentSum + nums[i]);
      bestSum = Math.max(bestSum, currentSum);
    }
    return bestSum;
  }
}
