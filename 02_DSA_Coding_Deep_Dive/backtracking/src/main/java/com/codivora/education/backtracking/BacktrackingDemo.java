package com.codivora.education.backtracking;

import java.util.Arrays;

public final class BacktrackingDemo {

  private BacktrackingDemo() {}

  public static void main(String[] args) {
    int[] permInput = {1, 2, 3};
    System.out.println("Permutations input: " + Arrays.toString(permInput));
    System.out.println("Permutations: " + Permutations.permute(permInput));

    int[] subsetInput = {1, 2, 3};
    System.out.println();
    System.out.println("Subsets input: " + Arrays.toString(subsetInput));
    System.out.println("Subsets: " + Subsets.subsets(subsetInput));
  }
}
