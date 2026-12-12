package com.codivora.education.heapstopk;

import java.util.Arrays;
import java.util.Collections;

public final class HIndex {

  private HIndex() {}

  public static int hIndex(int[] citations) {
    Integer[] sorted = Arrays.stream(citations).boxed().toArray(Integer[]::new);
    Arrays.sort(sorted, Collections.reverseOrder());
    int h = 0;
    for (int i = 0; i < sorted.length; i++) {
      if (sorted[i] >= i + 1) {
        h = i + 1;
      } else {
        break;
      }
    }
    return h;
  }
}
