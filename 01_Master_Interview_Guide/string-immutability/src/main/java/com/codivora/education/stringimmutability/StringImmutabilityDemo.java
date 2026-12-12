package com.codivora.education.stringimmutability;

public final class StringImmutabilityDemo {

  private StringImmutabilityDemo() {}

  static void demonstratePoolIdentity() {
    String a = "hello";
    String b = "hello";
    String c = new String("hello");
    System.out.println("=== String Pool Identity ===");
    System.out.println("a = \"hello\" (literal), b = \"hello\" (literal)");
    System.out.println("a == b            -> " + (a == b));
    System.out.println("a.equals(b)       -> " + a.equals(b));
    System.out.println("c = new String(\"hello\")");
    System.out.println("a == c            -> " + (a == c));
    System.out.println("a.equals(c)       -> " + a.equals(c));
    System.out.println("c.intern() == a   -> " + (c.intern() == a));
  }

  static void demonstrateImmutabilityOnConcat() {
    System.out.println();
    System.out.println("=== Concatenation Never Mutates the Original ===");
    String original = "Hyderabad";
    String concatenated = original.concat(" Interview");
    String plusResult = original + " Prep";
    System.out.println("original            -> " + original);
    System.out.println("original.concat(..) -> " + concatenated);
    System.out.println("original + \" Prep\"  -> " + plusResult);
    System.out.println("original unchanged after both operations -> " + original);
  }

  static long timeNaiveConcatenation(int iterations) {
    long start = System.nanoTime();
    String result = "";
    for (int i = 0; i < iterations; i++) {
      result += "x";
    }
    long elapsed = System.nanoTime() - start;
    System.out.println("naive += result length -> " + result.length());
    return elapsed;
  }

  static long timeStringBuilderConcatenation(int iterations) {
    long start = System.nanoTime();
    StringBuilder builder = new StringBuilder();
    for (int i = 0; i < iterations; i++) {
      builder.append("x");
    }
    long elapsed = System.nanoTime() - start;
    System.out.println("StringBuilder result length -> " + builder.length());
    return elapsed;
  }

  static void demonstratePerformanceGap(int iterations) {
    System.out.println();
    System.out.println(
        "=== O(n^2) String += vs O(n) StringBuilder, " + iterations + " iterations ===");
    long naiveNanos = timeNaiveConcatenation(iterations);
    long builderNanos = timeStringBuilderConcatenation(iterations);
    System.out.println("naive String +=   elapsed nanos -> " + naiveNanos);
    System.out.println("StringBuilder     elapsed nanos -> " + builderNanos);
    System.out.printf("StringBuilder was %.1fx faster%n", (double) naiveNanos / builderNanos);
  }

  public static void main(String[] args) {
    demonstratePoolIdentity();
    demonstrateImmutabilityOnConcat();
    demonstratePerformanceGap(20_000);
  }
}
