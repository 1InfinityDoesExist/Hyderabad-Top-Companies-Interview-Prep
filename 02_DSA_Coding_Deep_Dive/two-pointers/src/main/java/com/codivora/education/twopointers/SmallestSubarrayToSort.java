package com.codivora.education.twopointers;

public final class SmallestSubarrayToSort {

  private SmallestSubarrayToSort() {}

  public static int findUnsortedSubarray(int[] nums) {
    int n = nums.length, start = -1, end = -1;
    for (int i = 0; i < n - 1; i++) {
      if (nums[i] > nums[i + 1]) {
        start = i;
        break;
      }
    }
    if (start == -1) return 0;
    for (int i = n - 1; i > 0; i--) {
      if (nums[i] < nums[i - 1]) {
        end = i;
        break;
      }
    }
    int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
    for (int i = start; i <= end; i++) {
      min = Math.min(min, nums[i]);
      max = Math.max(max, nums[i]);
    }
    while (start > 0 && nums[start - 1] > min) start--;
    while (end < n - 1 && nums[end + 1] < max) end++;
    return end - start + 1;
  }
}
