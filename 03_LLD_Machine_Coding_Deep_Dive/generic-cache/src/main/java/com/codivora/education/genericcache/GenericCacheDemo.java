package com.codivora.education.genericcache;

import java.util.List;

public final class GenericCacheDemo {

  private GenericCacheDemo() {}

  public static void main(String[] args) {
    System.out.println("=== Plain eviction: oldest untouched key leaves ===");
    LruPolicy<String> plainPolicy = new LruPolicy<>();
    GenericCache<String, String> plain = new GenericCache<>(3, plainPolicy);
    put(plain, plainPolicy, "user:1", "Asha");
    put(plain, plainPolicy, "user:2", "Bilal");
    put(plain, plainPolicy, "user:3", "Chitra");
    put(plain, plainPolicy, "user:4", "Dev");
    report(plain);

    System.out.println();
    System.out.println("=== Access promotes: a get changes who gets evicted ===");
    LruPolicy<String> promotingPolicy = new LruPolicy<>();
    GenericCache<String, String> promoting = new GenericCache<>(3, promotingPolicy);
    put(promoting, promotingPolicy, "user:1", "Asha");
    put(promoting, promotingPolicy, "user:2", "Bilal");
    put(promoting, promotingPolicy, "user:3", "Chitra");
    System.out.println("get(user:1) -> " + promoting.get("user:1"));
    System.out.println("  policy order now " + promotingPolicy);
    put(promoting, promotingPolicy, "user:4", "Dev");
    report(promoting);

    System.out.println();
    System.out.println("=== Miss on an evicted key ===");
    System.out.println("plain.get(user:1)     -> " + plain.get("user:1"));
    System.out.println("promoting.get(user:1) -> " + promoting.get("user:1"));
    System.out.println("promoting.get(user:2) -> " + promoting.get("user:2"));
    System.out.println(
        "same workload, different victim: plain evicted user:1, promoting evicted user:2");
  }

  private static void put(
      GenericCache<String, String> cache, LruPolicy<String> policy, String key, String value) {
    cache.put(key, value);
    System.out.println(
        "put(" + key + ", " + value + ") size=" + cache.size() + " policy order " + policy);
  }

  private static void report(GenericCache<String, String> cache) {
    List<String> keys = List.of("user:1", "user:2", "user:3", "user:4");
    keys.forEach(key -> System.out.println("  contains " + key + " = " + cache.containsKey(key)));
  }
}
