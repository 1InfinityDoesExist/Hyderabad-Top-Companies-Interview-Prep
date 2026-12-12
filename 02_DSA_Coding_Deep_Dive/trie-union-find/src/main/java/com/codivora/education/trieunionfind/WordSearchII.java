package com.codivora.education.trieunionfind;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class WordSearchII {

  private WordSearchII() {}

  public static List<String> findWords(char[][] board, String[] words) {
    TrieNode root = new TrieNode();
    for (String word : words) {
      TrieNode node = root;
      for (char c : word.toCharArray()) {
        node = node.children.computeIfAbsent(c, key -> new TrieNode());
      }
      node.word = word;
    }
    List<String> found = new ArrayList<>();
    for (int r = 0; r < board.length; r++) {
      for (int c = 0; c < board[0].length; c++) explore(board, r, c, root, found);
    }
    return found;
  }

  private static void explore(char[][] board, int r, int c, TrieNode node, List<String> found) {
    if (r < 0 || r >= board.length || c < 0 || c >= board[0].length) return;
    char ch = board[r][c];
    if (ch == '#') return;
    TrieNode next = node.children.get(ch);
    if (next == null) return;
    if (next.word != null) {
      found.add(next.word);
      next.word = null;
    }
    board[r][c] = '#';
    explore(board, r + 1, c, next, found);
    explore(board, r - 1, c, next, found);
    explore(board, r, c + 1, next, found);
    explore(board, r, c - 1, next, found);
    board[r][c] = ch;
  }

  private static final class TrieNode {

    private final Map<Character, TrieNode> children = new HashMap<>();
    private String word;
  }
}
