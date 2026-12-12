package com.codivora.education.slidingwindow;

public final class SlidingWindowDemo {

  private SlidingWindowDemo() {}

  public static void main(String[] args) {
    String s = "abcabcbb";
    System.out.println("Input string: \"" + s + "\"");
    System.out.println(
        "Longest substring without repeat: "
            + LongestSubstringWithoutRepeat.lengthOfLongestSubstring(s));

    String kDistinctInput = "eceba";
    System.out.println();
    System.out.println("Input string: \"" + kDistinctInput + "\"");
    for (int k = 1; k <= 3; k++) {
      System.out.println(
          "Longest substring with at most "
              + k
              + " distinct: "
              + LongestSubstringKDistinct.lengthOfLongestSubstringKDistinct(kDistinctInput, k));
    }

    String[] parenInputs = {"(()", ")()())", "", "()(()"};
    System.out.println();
    for (String input : parenInputs) {
      System.out.println(
          "Longest valid parentheses in \""
              + input
              + "\": "
              + LongestValidParentheses.longestValidParentheses(input));
    }
  }
}
