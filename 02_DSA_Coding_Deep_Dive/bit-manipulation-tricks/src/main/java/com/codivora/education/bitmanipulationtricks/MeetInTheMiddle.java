package com.codivora.education.bitmanipulationtricks;

import java.util.Arrays;

public final class MeetInTheMiddle {

  private MeetInTheMiddle() {}

  public static int maxSubsetSumUnder(int[] nums, int limit) {
    int half = nums.length / 2;
    int[] sumsA = allSubsetSums(Arrays.copyOfRange(nums, 0, half));
    int[] sumsB = allSubsetSums(Arrays.copyOfRange(nums, half, nums.length));
    Arrays.sort(sumsB);
    int best = 0;
    for (int sum : sumsA) {
      if (sum > limit) continue;
      int index = upperBound(sumsB, limit - sum);
      if (index >= 0) best = Math.max(best, sum + sumsB[index]);
    }
    return best;
  }

  private static int[] allSubsetSums(int[] arr) {
    int[] sums = new int[1 << arr.length];
    for (int mask = 0; mask < (1 << arr.length); mask++) {
      int total = 0;
      for (int i = 0; i < arr.length; i++) {
        if ((mask & (1 << i)) != 0) total += arr[i];
      }
      sums[mask] = total;
    }
    return sums;
  }

  private static int upperBound(int[] sorted, int limit) {
    int lo = 0, hi = sorted.length - 1, best = -1;
    while (lo <= hi) {
      int mid = (lo + hi) >>> 1;
      if (sorted[mid] <= limit) {
        best = mid;
        lo = mid + 1;
      } else {
        hi = mid - 1;
      }
    }
    return best;
  }
}
