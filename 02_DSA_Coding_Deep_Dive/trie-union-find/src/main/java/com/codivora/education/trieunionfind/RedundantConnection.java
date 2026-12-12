package com.codivora.education.trieunionfind;

public final class RedundantConnection {

  private RedundantConnection() {}

  public static int[] findRedundantConnection(int[][] edges) {
    UnionFind unionFind = new UnionFind(edges.length + 1);
    for (int[] edge : edges) {
      if (!unionFind.union(edge[0], edge[1])) {
        return edge;
      }
    }
    return new int[0];
  }
}
