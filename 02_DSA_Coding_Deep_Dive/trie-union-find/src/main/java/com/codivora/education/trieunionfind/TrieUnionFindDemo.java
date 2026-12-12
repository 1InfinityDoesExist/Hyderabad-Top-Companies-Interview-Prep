package com.codivora.education.trieunionfind;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class TrieUnionFindDemo {

  private TrieUnionFindDemo() {}

  public static void main(String[] args) {
    UnionFind unionFind = new UnionFind(6);
    System.out.println("UnionFind over 6 singleton sets {0..5}");
    System.out.println("union(0, 1) = " + unionFind.union(0, 1));
    System.out.println("union(1, 2) = " + unionFind.union(1, 2));
    System.out.println("union(0, 2) already connected -> " + unionFind.union(0, 2));
    System.out.println("union(3, 4) = " + unionFind.union(3, 4));
    System.out.println("find(2) == find(0) -> " + (unionFind.find(2) == unionFind.find(0)));
    System.out.println("find(4) == find(0) -> " + (unionFind.find(4) == unionFind.find(0)));
    System.out.println();

    int[][] edges = {{1, 2}, {1, 3}, {2, 3}};
    System.out.println("RedundantConnection edges: " + Arrays.deepToString(edges));
    System.out.println(
        "Redundant edge: " + Arrays.toString(RedundantConnection.findRedundantConnection(edges)));

    int[][] treeEdges = {{0, 1}, {1, 2}, {2, 3}};
    int[][] cyclicEdges = {{0, 1}, {1, 2}, {2, 0}, {2, 3}};
    System.out.println();
    System.out.println("UndirectedCycleDetection edges: " + Arrays.deepToString(treeEdges));
    System.out.println("Has cycle: " + UndirectedCycleDetection.hasCycle(4, treeEdges));
    System.out.println("UndirectedCycleDetection edges: " + Arrays.deepToString(cyclicEdges));
    System.out.println("Has cycle: " + UndirectedCycleDetection.hasCycle(4, cyclicEdges));

    List<List<String>> accounts = new ArrayList<>();
    accounts.add(List.of("John", "johnsmith@mail.com", "john_newyork@mail.com"));
    accounts.add(List.of("John", "johnsmith@mail.com", "john00@mail.com"));
    accounts.add(List.of("Mary", "mary@mail.com"));
    accounts.add(List.of("John", "johnnybravo@mail.com"));

    System.out.println();
    System.out.println("AccountsMerge input:");
    accounts.forEach(account -> System.out.println("  " + account));
    System.out.println("AccountsMerge merged:");
    AccountsMerge.accountsMerge(accounts).forEach(account -> System.out.println("  " + account));

    Trie trie = new Trie();
    trie.insert("apple");
    System.out.println();
    System.out.println("Trie: inserted \"apple\"");
    System.out.println("search(\"apple\") = " + trie.search("apple"));
    System.out.println("search(\"app\") = " + trie.search("app"));
    System.out.println("startsWith(\"app\") = " + trie.startsWith("app"));
    trie.insert("app");
    System.out.println("after inserting \"app\": search(\"app\") = " + trie.search("app"));

    char[][] board = {
      {'o', 'a', 'a', 'n'},
      {'e', 't', 'a', 'e'},
      {'i', 'h', 'k', 'r'},
      {'i', 'f', 'l', 'v'}
    };
    String[] words = {"oath", "pea", "eat", "rain", "oathf"};
    System.out.println();
    System.out.println("WordSearchII board:");
    for (char[] row : board) {
      System.out.println("  " + Arrays.toString(row));
    }
    System.out.println("WordSearchII dictionary: " + Arrays.toString(words));
    System.out.println("Words found: " + WordSearchII.findWords(board, words));
  }
}
