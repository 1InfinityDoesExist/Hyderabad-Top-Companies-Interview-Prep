package com.codivora.education.slidingwindow;

import java.util.HashMap;
import java.util.Map;

public final class LongestSubstringWithoutRepeat {

  private LongestSubstringWithoutRepeat() {}

  public static int lengthOfLongestSubstring(String s) {
    Map<Character, Integer> lastSeen = new HashMap<>();
    int windowStart = 0, best = 0;
    for (int windowEnd = 0; windowEnd < s.length(); windowEnd++) {
      char c = s.charAt(windowEnd);
      if (lastSeen.containsKey(c) && lastSeen.get(c) >= windowStart) {
        windowStart = lastSeen.get(c) + 1;
      }
      lastSeen.put(c, windowEnd);
      best = Math.max(best, windowEnd - windowStart + 1);
    }
    return best;
  }
}
