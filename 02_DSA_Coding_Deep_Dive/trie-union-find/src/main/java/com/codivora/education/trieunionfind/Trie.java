package com.codivora.education.trieunionfind;

public final class Trie {

  private final Trie[] children = new Trie[26];
  private boolean isWord;

  public void insert(String word) {
    Trie node = this;
    for (char c : word.toCharArray()) {
      int i = c - 'a';
      if (node.children[i] == null) node.children[i] = new Trie();
      node = node.children[i];
    }
    node.isWord = true;
  }

  public boolean search(String word) {
    Trie node = traverse(word);
    return node != null && node.isWord;
  }

  public boolean startsWith(String prefix) {
    return traverse(prefix) != null;
  }

  private Trie traverse(String s) {
    Trie node = this;
    for (char c : s.toCharArray()) {
      int i = c - 'a';
      if (node.children[i] == null) return null;
      node = node.children[i];
    }
    return node;
  }
}
