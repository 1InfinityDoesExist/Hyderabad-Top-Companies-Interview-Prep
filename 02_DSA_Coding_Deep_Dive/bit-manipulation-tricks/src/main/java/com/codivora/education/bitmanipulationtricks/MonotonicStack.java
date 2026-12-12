package com.codivora.education.bitmanipulationtricks;

import java.util.ArrayDeque;
import java.util.Deque;

public final class MonotonicStack {

  private MonotonicStack() {}

  public static int[] dailyTemperatures(int[] temps) {
    int[] result = new int[temps.length];
    Deque<Integer> stack = new ArrayDeque<>();
    for (int i = 0; i < temps.length; i++) {
      while (!stack.isEmpty() && temps[i] > temps[stack.peek()]) {
        int idx = stack.pop();
        result[idx] = i - idx;
      }
      stack.push(i);
    }
    return result;
  }
}
