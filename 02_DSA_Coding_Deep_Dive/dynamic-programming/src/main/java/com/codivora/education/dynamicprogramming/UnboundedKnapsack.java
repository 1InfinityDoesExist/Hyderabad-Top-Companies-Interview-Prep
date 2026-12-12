package com.codivora.education.dynamicprogramming;

public final class UnboundedKnapsack {

  private UnboundedKnapsack() {}

  public static int unboundedKnapsack(int[] weights, int[] values, int capacity) {
    int[] dp = new int[capacity + 1];
    for (int c = 1; c <= capacity; c++) {
      for (int i = 0; i < weights.length; i++) {
        if (weights[i] <= c) dp[c] = Math.max(dp[c], values[i] + dp[c - weights[i]]);
      }
    }
    return dp[capacity];
  }
}
