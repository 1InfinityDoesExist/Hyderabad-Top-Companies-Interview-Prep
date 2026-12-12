package com.codivora.education.dynamicprogramming;

import java.util.Arrays;
import java.util.List;

public final class DynamicProgrammingDemo {

  private DynamicProgrammingDemo() {}

  public static void main(String[] args) {
    int[] weights = {1, 3, 4, 5};
    int[] values = {1, 4, 5, 7};
    int capacity = 7;
    System.out.println(
        "Knapsack weights="
            + Arrays.toString(weights)
            + " values="
            + Arrays.toString(values)
            + " capacity="
            + capacity);
    System.out.println("Knapsack best value: " + Knapsack.knapsack(weights, values, capacity));
    System.out.println(
        "UnboundedKnapsack best value: "
            + UnboundedKnapsack.unboundedKnapsack(weights, values, capacity));

    int roomyCapacity = 10;
    System.out.println();
    System.out.println("Same items at capacity=" + roomyCapacity + " (reuse now pays off)");
    System.out.println("Knapsack best value: " + Knapsack.knapsack(weights, values, roomyCapacity));
    System.out.println(
        "UnboundedKnapsack best value: "
            + UnboundedKnapsack.unboundedKnapsack(weights, values, roomyCapacity));

    int[] coins = {1, 2, 5};
    int amount = 11;
    System.out.println();
    System.out.println("CoinChange coins=" + Arrays.toString(coins) + " amount=" + amount);
    System.out.println("CoinChange fewest coins: " + CoinChange.coinChange(coins, amount));

    String text1 = "abcde";
    String text2 = "ace";
    System.out.println();
    System.out.println("LongestCommonSubsequence(\"" + text1 + "\", \"" + text2 + "\")");
    System.out.println(
        "LCS length: " + LongestCommonSubsequence.longestCommonSubsequence(text1, text2));

    String word1 = "horse";
    String word2 = "ros";
    System.out.println();
    System.out.println("EditDistance(\"" + word1 + "\", \"" + word2 + "\")");
    System.out.println("Edit distance: " + EditDistance.minDistance(word1, word2));

    String breakable = "leetcode";
    List<String> dict1 = List.of("leet", "code");
    System.out.println();
    System.out.println("WordBreak(\"" + breakable + "\", " + dict1 + ")");
    System.out.println("Can segment: " + WordBreak.wordBreak(breakable, dict1));

    String unbreakable = "catsandog";
    List<String> dict2 = List.of("cats", "dog", "sand", "and", "cat");
    System.out.println("WordBreak(\"" + unbreakable + "\", " + dict2 + ")");
    System.out.println("Can segment: " + WordBreak.wordBreak(unbreakable, dict2));

    int[][] grid = {
      {1, 3, 1},
      {1, 5, 1},
      {4, 2, 1}
    };
    System.out.println();
    System.out.println("MaxPathSumMatrix grid:");
    for (int[] row : grid) {
      System.out.println("  " + Arrays.toString(row));
    }
    System.out.println("Max path sum: " + MaxPathSumMatrix.maxPathSum(grid));
  }
}
