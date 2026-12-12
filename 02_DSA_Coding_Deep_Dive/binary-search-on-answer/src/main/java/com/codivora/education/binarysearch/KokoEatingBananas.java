package com.codivora.education.binarysearch;

import java.util.Arrays;

public final class KokoEatingBananas {

  private KokoEatingBananas() {}

  public static int minEatingSpeed(int[] piles, int h) {
    int lo = 1, hi = Arrays.stream(piles).max().getAsInt();
    while (lo < hi) {
      int mid = lo + (hi - lo) / 2;
      long hoursNeeded = 0;
      for (int pile : piles) hoursNeeded += (pile + mid - 1) / mid;
      if (hoursNeeded <= h) {
        hi = mid;
      } else {
        lo = mid + 1;
      }
    }
    return lo;
  }
}
