package com.codivora.education.bitmanipulationtricks;

public final class XorTrick {

  private XorTrick() {}

  public static int singleNumber(int[] nums) {
    int result = 0;
    for (int n : nums) result ^= n;
    return result;
  }
}
