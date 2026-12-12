package com.codivora.education.hashmapinternals;

public final class HashMapInternalsDemo {

  private HashMapInternalsDemo() {}

  static void demonstrateResize() {
    System.out.println("=== Resize-and-Rehash When Load Factor Is Exceeded ===");
    SimpleHashMap<Integer, String> map = new SimpleHashMap<>();
    System.out.println("initial capacity -> " + map.capacity());
    for (int i = 0; i < 13; i++) {
      map.put(i, "value-" + i);
    }
    System.out.println("after inserting 13 entries (threshold was capacity*0.75=12)");
    System.out.println("size     -> " + map.size());
    System.out.println("capacity -> " + map.capacity());
    boolean allRetrievable =
        "value-0".equals(map.get(0).orElseThrow()) && "value-12".equals(map.get(12).orElseThrow());
    System.out.println("all entries still retrievable -> " + allRetrievable);
  }

  static void demonstrateCollisionHandling() {
    System.out.println();
    System.out.println("=== Collision Handling via Chained Nodes ===");
    SimpleHashMap<CollidingKey, String> map = new SimpleHashMap<>();
    CollidingKey first = new CollidingKey("alpha", 42);
    CollidingKey second = new CollidingKey("beta", 42);
    map.put(first, "first-value");
    map.put(second, "second-value");
    System.out.println("first.hashCode()  -> " + first.hashCode());
    System.out.println("second.hashCode() -> " + second.hashCode());
    System.out.println("both keys hash to the same bucket, chained via linked nodes");
    System.out.println("get(first)  -> " + map.get(first).orElseThrow());
    System.out.println("get(second) -> " + map.get(second).orElseThrow());
    System.out.println("size after two colliding puts -> " + map.size());
  }

  public static void main(String[] args) {
    demonstrateResize();
    demonstrateCollisionHandling();
  }

  private static final class CollidingKey {
    private final String label;
    private final int fixedHash;

    CollidingKey(String label, int fixedHash) {
      this.label = label;
      this.fixedHash = fixedHash;
    }

    @Override
    public int hashCode() {
      return fixedHash;
    }

    @Override
    public boolean equals(Object other) {
      if (this == other) {
        return true;
      }
      if (!(other instanceof CollidingKey that)) {
        return false;
      }
      return label.equals(that.label);
    }

    @Override
    public String toString() {
      return label;
    }
  }
}
