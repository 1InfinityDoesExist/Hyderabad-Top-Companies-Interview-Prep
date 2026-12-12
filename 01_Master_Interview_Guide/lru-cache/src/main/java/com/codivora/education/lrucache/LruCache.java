package com.codivora.education.lrucache;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class LruCache {

  private final int capacity;
  private final Map<Integer, Node> index = new HashMap<>();
  private final Node head = new Node(-1, -1);
  private final Node tail = new Node(-1, -1);

  public LruCache(int capacity) {
    this.capacity = capacity;
    head.next = tail;
    tail.prev = head;
  }

  public Optional<Integer> get(int key) {
    Node node = index.get(key);
    if (node == null) {
      return Optional.empty();
    }
    moveToFront(node);
    return Optional.of(node.value);
  }

  public void put(int key, int value) {
    Node existing = index.get(key);
    if (existing != null) {
      existing.value = value;
      moveToFront(existing);
      return;
    }
    if (index.size() >= capacity) {
      evictLeastRecentlyUsed();
    }
    Node node = new Node(key, value);
    index.put(key, node);
    addToFront(node);
  }

  public int size() {
    return index.size();
  }

  private void moveToFront(Node node) {
    removeNode(node);
    addToFront(node);
  }

  private void addToFront(Node node) {
    node.prev = head;
    node.next = head.next;
    head.next.prev = node;
    head.next = node;
  }

  private void removeNode(Node node) {
    node.prev.next = node.next;
    node.next.prev = node.prev;
  }

  private void evictLeastRecentlyUsed() {
    Node leastRecentlyUsed = tail.prev;
    removeNode(leastRecentlyUsed);
    index.remove(leastRecentlyUsed.key);
  }

  private static final class Node {
    final int key;
    int value;
    Node prev;
    Node next;

    Node(int key, int value) {
      this.key = key;
      this.value = value;
    }
  }
}
