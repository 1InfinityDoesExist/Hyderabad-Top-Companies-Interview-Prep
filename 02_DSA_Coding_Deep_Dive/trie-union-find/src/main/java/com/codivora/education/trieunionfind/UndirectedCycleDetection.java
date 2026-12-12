package com.codivora.education.trieunionfind;

public final class UndirectedCycleDetection {

  private UndirectedCycleDetection() {}

  public static boolean hasCycle(int n, int[][] edges) {
    UnionFind uf = new UnionFind(n);
    for (int[] edge : edges) {
      if (!uf.union(edge[0], edge[1])) return true;
    }
    return false;
  }
}
