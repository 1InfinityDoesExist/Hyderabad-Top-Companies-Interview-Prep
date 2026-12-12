package com.codivora.education.lrucache;

public final class LruCacheDemo {

  private LruCacheDemo() {}

  static void demonstrateCapacityEviction() {
    System.out.println("=== Capacity Eviction (capacity=3) ===");
    LruCache cache = new LruCache(3);
    cache.put(1, 100);
    cache.put(2, 200);
    cache.put(3, 300);
    System.out.println("inserted keys 1, 2, 3");
    cache.put(4, 400);
    System.out.println("inserted key 4 -> capacity exceeded, evicts key 1 (least recently used)");
    System.out.println("get(1) -> " + cache.get(1));
    System.out.println("get(2) -> " + cache.get(2));
    System.out.println("get(3) -> " + cache.get(3));
    System.out.println("get(4) -> " + cache.get(4));
  }

  static void demonstrateGetPromotesToMostRecentlyUsed() {
    System.out.println();
    System.out.println("=== get() Promotes a Key to Most-Recently-Used (capacity=3) ===");
    LruCache cache = new LruCache(3);
    cache.put(1, 100);
    cache.put(2, 200);
    cache.put(3, 300);
    System.out.println("inserted keys 1, 2, 3, then get(1) to promote key 1");
    cache.get(1);
    cache.put(4, 400);
    System.out.println("inserted key 4 -> evicts key 2 instead of key 1, because key 1 was");
    System.out.println("just accessed and key 2 became the least recently used");
    System.out.println("get(1) -> " + cache.get(1));
    System.out.println("get(2) -> " + cache.get(2));
    System.out.println("get(3) -> " + cache.get(3));
    System.out.println("get(4) -> " + cache.get(4));
  }

  public static void main(String[] args) {
    demonstrateCapacityEviction();
    demonstrateGetPromotesToMostRecentlyUsed();
  }
}
