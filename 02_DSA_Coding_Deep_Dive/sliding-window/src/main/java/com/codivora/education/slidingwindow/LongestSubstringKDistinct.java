package com.codivora.education.slidingwindow;

import java.util.HashMap;
import java.util.Map;

public final class LongestSubstringKDistinct {

  private LongestSubstringKDistinct() {}

  public static int lengthOfLongestSubstringKDistinct(String s, int k) {
    Map<Character, Integer> counts = new HashMap<>();
    int windowStart = 0, best = 0;
    for (int windowEnd = 0; windowEnd < s.length(); windowEnd++) {
      counts.merge(s.charAt(windowEnd), 1, Integer::sum);
      while (counts.size() > k) {
        char left = s.charAt(windowStart++);
        if (counts.merge(left, -1, Integer::sum) == 0) counts.remove(left);
      }
      best = Math.max(best, windowEnd - windowStart + 1);
    }
    return best;
  }
}
