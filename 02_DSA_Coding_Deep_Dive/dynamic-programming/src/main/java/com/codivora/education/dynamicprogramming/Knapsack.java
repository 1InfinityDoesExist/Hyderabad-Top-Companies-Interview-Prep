package com.codivora.education.dynamicprogramming;

public final class Knapsack {

  private Knapsack() {}

  public static int knapsack(int[] weights, int[] values, int capacity) {
    int n = weights.length;
    int[][] dp = new int[n + 1][capacity + 1];
    for (int i = 1; i <= n; i++) {
      for (int c = 0; c <= capacity; c++) {
        dp[i][c] = dp[i - 1][c];
        if (weights[i - 1] <= c) {
          dp[i][c] = Math.max(dp[i][c], values[i - 1] + dp[i - 1][c - weights[i - 1]]);
        }
      }
    }
    return dp[n][capacity];
  }
}
