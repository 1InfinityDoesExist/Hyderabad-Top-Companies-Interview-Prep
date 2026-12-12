package com.codivora.education.streamslaziness;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public final class StreamsLazinessOptionalDemo {

  private static final List<String> NAMES = List.of("Bo", "Ed", "Aisha", "Chetan", "Divya");

  private StreamsLazinessOptionalDemo() {}

  static void demonstrateLaziness() {
    System.out.println(
        "=== Stream Laziness: filter -> map -> findFirst, one element at a time ===");
    Optional<String> result =
        NAMES.stream()
            .filter(
                name -> {
                  System.out.println("  filtering " + name);
                  return name.length() > 3;
                })
            .map(
                name -> {
                  System.out.println("    mapping " + name);
                  return name.toUpperCase();
                })
            .findFirst();
    System.out.println("result -> " + result.orElse("none"));
    System.out.println("notice: names after the first match are never even filtered");
  }

  static Optional<String> findNameStartingWith(char prefix) {
    return NAMES.stream().filter(name -> name.charAt(0) == prefix).findFirst();
  }

  static void demonstrateOptionalUsage() {
    System.out.println();
    System.out.println("=== Optional: safe chaining vs unsafe .get() ===");
    String found =
        findNameStartingWith('C')
            .map(String::toUpperCase)
            .filter(name -> name.length() > 3)
            .orElseGet(() -> "DEFAULT");
    System.out.println("findNameStartingWith('C') chained safely -> " + found);

    try {
      findNameStartingWith('Z')
          .orElseThrow(() -> new NoSuchElementException("no name starts with Z"));
    } catch (NoSuchElementException e) {
      System.out.println("orElseThrow correctly raised -> " + e.getMessage());
    }

    try {
      unsafeGetExample();
    } catch (NoSuchElementException e) {
      System.out.println("unsafeGetExample() blew up as expected -> " + e.getMessage());
    }
  }

  static String unsafeGetExample() {
    Optional<String> found = findNameStartingWith('Z');
    return found.get();
  }

  public static void main(String[] args) {
    demonstrateLaziness();
    demonstrateOptionalUsage();
  }
}
