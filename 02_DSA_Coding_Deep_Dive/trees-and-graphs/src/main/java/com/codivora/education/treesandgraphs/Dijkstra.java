package com.codivora.education.treesandgraphs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public final class Dijkstra {

  private Dijkstra() {}

  public static int[] dijkstra(int n, int[][] edges, int source) {
    List<List<int[]>> adj = new ArrayList<>();
    for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
    for (int[] edge : edges) adj.get(edge[0]).add(new int[] {edge[1], edge[2]});
    int[] dist = new int[n];
    Arrays.fill(dist, Integer.MAX_VALUE);
    dist[source] = 0;
    PriorityQueue<int[]> heap = new PriorityQueue<>(Comparator.comparingInt(entry -> entry[1]));
    heap.add(new int[] {source, 0});
    while (!heap.isEmpty()) {
      int[] top = heap.poll();
      if (top[1] > dist[top[0]]) continue;
      for (int[] edge : adj.get(top[0])) {
        int candidate = dist[top[0]] + edge[1];
        if (candidate < dist[edge[0]]) {
          dist[edge[0]] = candidate;
          heap.add(new int[] {edge[0], candidate});
        }
      }
    }
    return dist;
  }
}
