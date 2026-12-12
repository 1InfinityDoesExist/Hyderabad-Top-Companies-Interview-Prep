package com.codivora.education.bitmanipulationtricks;

public final class BitTricks {

  private BitTricks() {}

  public static int hammingWeight(int n) {
    int count = 0;
    while (n != 0) {
      n &= (n - 1);
      count++;
    }
    return count;
  }

  public static boolean isPowerOfTwo(int n) {
    return n > 0 && (n & (n - 1)) == 0;
  }

  public static long power(long base, long exponent, long mod) {
    long result = 1;
    base %= mod;
    while (exponent > 0) {
      if ((exponent & 1) == 1) result = result * base % mod;
      base = base * base % mod;
      exponent >>= 1;
    }
    return result;
  }
}
