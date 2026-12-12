package com.codivora.education.arraysmatrixgreedy;

import java.util.Arrays;
import java.util.Comparator;

public final class MaxLengthPairChain {

  private MaxLengthPairChain() {}

  public static int findLongestChain(int[][] pairs) {
    Arrays.sort(pairs, Comparator.comparingInt(pair -> pair[1]));
    int count = 0, currentEnd = Integer.MIN_VALUE;
    for (int[] pair : pairs) {
      if (pair[0] > currentEnd) {
        count++;
        currentEnd = pair[1];
      }
    }
    return count;
  }
}
