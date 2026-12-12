package com.codivora.education.treesandgraphs;

import java.util.ArrayDeque;
import java.util.Queue;

public final class RottenOranges {

  private RottenOranges() {}

  public static int orangesRotting(int[][] grid) {
    Queue<int[]> queue = new ArrayDeque<>();
    int fresh = 0;
    for (int r = 0; r < grid.length; r++) {
      for (int c = 0; c < grid[0].length; c++) {
        if (grid[r][c] == 2) queue.add(new int[] {r, c});
        if (grid[r][c] == 1) fresh++;
      }
    }
    int minutes = 0;
    int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    while (!queue.isEmpty() && fresh > 0) {
      int size = queue.size();
      for (int i = 0; i < size; i++) {
        int[] cell = queue.poll();
        for (int[] d : dirs) {
          int nr = cell[0] + d[0], nc = cell[1] + d[1];
          if (nr >= 0 && nr < grid.length && nc >= 0 && nc < grid[0].length && grid[nr][nc] == 1) {
            grid[nr][nc] = 2;
            fresh--;
            queue.add(new int[] {nr, nc});
          }
        }
      }
      minutes++;
    }
    return fresh == 0 ? minutes : -1;
  }
}
