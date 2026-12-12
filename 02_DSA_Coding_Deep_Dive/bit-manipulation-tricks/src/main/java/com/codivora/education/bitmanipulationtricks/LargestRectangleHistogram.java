package com.codivora.education.bitmanipulationtricks;

import java.util.ArrayDeque;
import java.util.Deque;

public final class LargestRectangleHistogram {

  private LargestRectangleHistogram() {}

  public static int largestRectangleArea(int[] heights) {
    Deque<Integer> stack = new ArrayDeque<>();
    int best = 0;
    for (int i = 0; i <= heights.length; i++) {
      int current = (i == heights.length) ? 0 : heights[i];
      while (!stack.isEmpty() && heights[stack.peek()] >= current) {
        int height = heights[stack.pop()];
        int width = stack.isEmpty() ? i : i - stack.peek() - 1;
        best = Math.max(best, height * width);
      }
      stack.push(i);
    }
    return best;
  }
}
