package com.codivora.education.hashmapinternals;

import java.util.Objects;
import java.util.Optional;

public final class SimpleHashMap<K, V> {

  private static final int DEFAULT_CAPACITY = 16;
  private static final double LOAD_FACTOR = 0.75;

  private Object[] buckets;
  private int capacity;
  private int size;

  public SimpleHashMap() {
    this.capacity = DEFAULT_CAPACITY;
    this.buckets = new Object[capacity];
  }

  public void put(K key, V value) {
    int h = spread(hashOf(key));
    int index = indexFor(h, capacity);
    Node<K, V> existing = findNode(bucketAt(index), h, key);
    if (existing != null) {
      existing.value = value;
      return;
    }
    Node<K, V> head = bucketAt(index);
    buckets[index] = new Node<>(h, key, value, head);
    size++;
    if (size > capacity * LOAD_FACTOR) {
      resize();
    }
  }

  public Optional<V> get(K key) {
    int h = spread(hashOf(key));
    int index = indexFor(h, capacity);
    Node<K, V> found = findNode(bucketAt(index), h, key);
    return found == null ? Optional.empty() : Optional.ofNullable(found.value);
  }

  public int size() {
    return size;
  }

  public int capacity() {
    return capacity;
  }

  private Node<K, V> findNode(Node<K, V> chainHead, int h, K key) {
    Node<K, V> cur = chainHead;
    while (cur != null) {
      if (cur.hash == h && Objects.equals(cur.key, key)) {
        return cur;
      }
      cur = cur.next;
    }
    return null;
  }

  @SuppressWarnings("unchecked")
  private Node<K, V> bucketAt(int index) {
    return (Node<K, V>) buckets[index];
  }

  private void resize() {
    int newCapacity = capacity * 2;
    Object[] newBuckets = new Object[newCapacity];
    for (Object bucket : buckets) {
      @SuppressWarnings("unchecked")
      Node<K, V> cur = (Node<K, V>) bucket;
      while (cur != null) {
        Node<K, V> next = cur.next;
        int newIndex = indexFor(cur.hash, newCapacity);
        @SuppressWarnings("unchecked")
        Node<K, V> newHead = (Node<K, V>) newBuckets[newIndex];
        cur.next = newHead;
        newBuckets[newIndex] = cur;
        cur = next;
      }
    }
    buckets = newBuckets;
    capacity = newCapacity;
  }

  private static int hashOf(Object key) {
    return key == null ? 0 : key.hashCode();
  }

  private static int spread(int hash) {
    return hash ^ (hash >>> 16);
  }

  private static int indexFor(int spreadHash, int capacity) {
    return spreadHash & (capacity - 1);
  }

  private static final class Node<K, V> {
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
