package com.codivora.education.collectionsinternals;

public class SimpleHashMap<K, V> {

  private static final float LOAD_FACTOR = 0.75f;

  private Node<K, V>[] table;
  private int size;

  @SuppressWarnings("unchecked")
  public SimpleHashMap(int initialCapacity) {
    if (Integer.bitCount(initialCapacity) != 1) {
      throw new IllegalArgumentException("capacity must be a power of two");
    }
    table = new Node[initialCapacity];
  }

  static int spread(Object key) {
    int h = key.hashCode();
    return h ^ (h >>> 16);
  }

  private int indexFor(int hash) {
    return hash & (table.length - 1);
  }

  public int bucketOf(K key) {
    return indexFor(spread(key));
  }

  public V put(K key, V value) {
    int hash = spread(key);
    int index = indexFor(hash);
    for (Node<K, V> node = table[index]; node != null; node = node.next) {
      if (node.hash == hash && node.key.equals(key)) {
        V old = node.value;
        node.value = value;
        return old;
      }
    }
    table[index] = new Node<>(hash, key, value, table[index]);
    if (++size > table.length * LOAD_FACTOR) {
      resize();
    }
    return null;
  }

  public V get(K key) {
    int hash = spread(key);
    for (Node<K, V> node = table[indexFor(hash)]; node != null; node = node.next) {
      if (node.hash == hash && node.key.equals(key)) {
        return node.value;
      }
    }
    return null;
  }

  @SuppressWarnings("unchecked")
  private void resize() {
    Node<K, V>[] old = table;
    table = new Node[old.length * 2];
    for (Node<K, V> head : old) {
      for (Node<K, V> node = head; node != null; ) {
        Node<K, V> next = node.next;
        int index = indexFor(node.hash);
        node.next = table[index];
        table[index] = node;
        node = next;
      }
    }
  }

  public int capacity() {
    return table.length;
  }

  public int size() {
    return size;
  }

  public int chainLengthAt(int index) {
    int length = 0;
    for (Node<K, V> node = table[index]; node != null; node = node.next) {
      length++;
    }
    return length;
  }

  public int resizeThreshold() {
    return (int) (table.length * LOAD_FACTOR);
  }

  private static class Node<K, V> {
    final int hash;
    final K key;
    V value;
    Node<K, V> next;

    Node(int hash, K key, V value, Node<K, V> next) {
      this.hash = hash;
      this.key = key;
      this.value = value;
      this.next = next;
    }
  }
}
