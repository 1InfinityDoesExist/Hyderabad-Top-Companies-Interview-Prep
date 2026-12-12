package com.codivora.education.arraysmatrixgreedy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public final class ExternalSorting {

  private ExternalSorting() {}

  public static List<Integer> kWayMerge(List<List<Integer>> sortedChunks) {
    PriorityQueue<int[]> heap = new PriorityQueue<>(Comparator.comparingInt(entry -> entry[0]));
    for (int i = 0; i < sortedChunks.size(); i++) {
      if (!sortedChunks.get(i).isEmpty()) heap.add(new int[] {sortedChunks.get(i).get(0), i, 0});
    }
    List<Integer> merged = new ArrayList<>();
    while (!heap.isEmpty()) {
      int[] top = heap.poll();
      merged.add(top[0]);
      int chunk = top[1], nextIndex = top[2] + 1;
      if (nextIndex < sortedChunks.get(chunk).size()) {
        heap.add(new int[] {sortedChunks.get(chunk).get(nextIndex), chunk, nextIndex});
      }
    }
    return merged;
  }
}
