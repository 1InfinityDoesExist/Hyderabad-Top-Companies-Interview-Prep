package com.codivora.education.treesandgraphs;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public final class TopologicalSort {

  private TopologicalSort() {}

  public static List<Integer> topologicalSort(int n, int[][] edges) {
    List<List<Integer>> adj = new ArrayList<>();
    for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
    int[] inDegree = new int[n];
    for (int[] edge : edges) {
      adj.get(edge[0]).add(edge[1]);
      inDegree[edge[1]]++;
    }
    Queue<Integer> queue = new ArrayDeque<>();
    for (int i = 0; i < n; i++) {
      if (inDegree[i] == 0) queue.add(i);
    }
    List<Integer> order = new ArrayList<>();
    while (!queue.isEmpty()) {
      int node = queue.poll();
      order.add(node);
      for (int next : adj.get(node)) {
        if (--inDegree[next] == 0) queue.add(next);
      }
    }
    return order.size() == n ? order : List.of();
  }
}
