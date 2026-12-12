package com.codivora.education.twopointers;

public final class MedianOfTwoSortedArrays {

  private MedianOfTwoSortedArrays() {}

  public static double findMedianSortedArrays(int[] a, int[] b) {
    if (a.length > b.length) return findMedianSortedArrays(b, a);
    int m = a.length, n = b.length, lo = 0, hi = m;
    while (lo <= hi) {
      int i = (lo + hi) / 2;
      int j = (m + n + 1) / 2 - i;
      int aLeft = (i == 0) ? Integer.MIN_VALUE : a[i - 1];
      int aRight = (i == m) ? Integer.MAX_VALUE : a[i];
      int bLeft = (j == 0) ? Integer.MIN_VALUE : b[j - 1];
      int bRight = (j == n) ? Integer.MAX_VALUE : b[j];
      if (aLeft <= bRight && bLeft <= aRight) {
        if (((m + n) & 1) == 1) return Math.max(aLeft, bLeft);
        return (Math.max(aLeft, bLeft) + Math.min(aRight, bRight)) / 2.0;
      }
      if (aLeft > bRight) {
        hi = i - 1;
      } else {
        lo = i + 1;
      }
    }
    throw new IllegalArgumentException("Input arrays are not sorted");
  }
}
