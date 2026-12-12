package com.codivora.education.binarysearch;

import java.util.Arrays;

public final class ShipWithinDays {

  private ShipWithinDays() {}

  public static int shipWithinDays(int[] weights, int days) {
    int lo = Arrays.stream(weights).max().getAsInt();
    int hi = Arrays.stream(weights).sum();
    while (lo < hi) {
      int mid = lo + (hi - lo) / 2;
      int needed = 1, load = 0;
      for (int w : weights) {
        if (load + w > mid) {
          needed++;
          load = 0;
        }
        load += w;
      }
      if (needed <= days) {
        hi = mid;
      } else {
        lo = mid + 1;
      }
    }
    return lo;
  }
}
