package com.codivora.education.prefixsumkadane;

import java.util.HashMap;
import java.util.Map;

public final class SubarraysDivByK {

  private SubarraysDivByK() {}

  public static int subarraysDivByK(int[] nums, int k) {
    Map<Integer, Integer> remainderCount = new HashMap<>();
    remainderCount.put(0, 1);
    int runningRemainder = 0, count = 0;
    for (int num : nums) {
      runningRemainder = ((runningRemainder + num) % k + k) % k;
      count += remainderCount.getOrDefault(runningRemainder, 0);
      remainderCount.merge(runningRemainder, 1, Integer::sum);
    }
    return count;
  }
}
