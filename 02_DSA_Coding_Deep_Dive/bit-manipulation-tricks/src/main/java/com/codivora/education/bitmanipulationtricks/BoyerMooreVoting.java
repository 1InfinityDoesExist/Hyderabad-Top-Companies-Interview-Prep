package com.codivora.education.bitmanipulationtricks;

public final class BoyerMooreVoting {

  private BoyerMooreVoting() {}

  public static int majorityElement(int[] nums) {
    int candidate = nums[0], count = 0;
    for (int n : nums) {
      if (count == 0) candidate = n;
      count += (n == candidate) ? 1 : -1;
    }
    return candidate;
  }
}
