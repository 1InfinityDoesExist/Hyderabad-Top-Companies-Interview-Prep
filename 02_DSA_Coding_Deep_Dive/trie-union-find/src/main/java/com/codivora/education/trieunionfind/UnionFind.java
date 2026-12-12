package com.codivora.education.trieunionfind;

public final class UnionFind {

  private final int[] parent;
  private final int[] rank;

  public UnionFind(int n) {
    parent = new int[n];
    rank = new int[n];
    for (int i = 0; i < n; i++) parent[i] = i;
  }

  public int find(int x) {
    if (parent[x] != x) parent[x] = find(parent[x]);
    return parent[x];
  }

  public boolean union(int x, int y) {
    int rootX = find(x), rootY = find(y);
    if (rootX == rootY) return false;
    if (rank[rootX] < rank[rootY]) {
      int t = rootX;
      rootX = rootY;
      rootY = t;
    }
    parent[rootY] = rootX;
    if (rank[rootX] == rank[rootY]) rank[rootX]++;
    return true;
  }
}
