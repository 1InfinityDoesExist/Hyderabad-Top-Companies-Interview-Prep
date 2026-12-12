package com.codivora.education.backtracking;

import java.util.ArrayList;
import java.util.List;

public final class Subsets {

  private Subsets() {}

  public static List<List<Integer>> subsets(int[] nums) {
    List<List<Integer>> result = new ArrayList<>();
    backtrackSubsets(nums, 0, new ArrayList<>(), result);
    return result;
  }

  private static void backtrackSubsets(
      int[] nums, int start, List<Integer> current, List<List<Integer>> result) {
    result.add(new ArrayList<>(current));
    for (int i = start; i < nums.length; i++) {
      current.add(nums[i]);
      backtrackSubsets(nums, i + 1, current, result);
      current.remove(current.size() - 1);
    }
  }
}
