package com.codivora.education.bitmanipulationtricks;

import java.util.ArrayList;
import java.util.List;

public final class CyclicSort {

  private CyclicSort() {}

  public static List<Integer> findDisappearedNumbers(int[] nums) {
    for (int i = 0; i < nums.length; i++) {
      while (nums[i] != nums[nums[i] - 1]) {
        int temp = nums[nums[i] - 1];
        nums[nums[i] - 1] = nums[i];
        nums[i] = temp;
      }
    }
    List<Integer> missing = new ArrayList<>();
    for (int i = 0; i < nums.length; i++) if (nums[i] != i + 1) missing.add(i + 1);
    return missing;
  }
}
