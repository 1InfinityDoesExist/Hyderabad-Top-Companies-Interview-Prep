package com.codivora.education.dclsingleton;

public final class DoubleCheckedLockingDemo {

  private DoubleCheckedLockingDemo() {}

  static void demonstrateBrokenSingleton() {
    System.out.println("=== BROKEN (non-volatile instance field) ===");
    BrokenDclSingleton first = BrokenDclSingleton.getInstance();
    BrokenDclSingleton second = BrokenDclSingleton.getInstance();
    System.out.println("first == second       -> " + (first == second));
    System.out.println("configName            -> " + first.getConfigName());
    System.out.println("connectionPoolSize    -> " + first.getConnectionPoolSize());
    System.out.println("initializedAtNanos    -> " + first.getInitializedAtNanos());
  }

  static void demonstrateCorrectSingleton() {
    System.out.println();
    System.out.println("=== CORRECT (volatile instance field) ===");
    CorrectDclSingleton first = CorrectDclSingleton.getInstance();
    CorrectDclSingleton second = CorrectDclSingleton.getInstance();
    System.out.println("first == second       -> " + (first == second));
    System.out.println("configName            -> " + first.getConfigName());
    System.out.println("connectionPoolSize    -> " + first.getConnectionPoolSize());
    System.out.println("initializedAtNanos    -> " + first.getInitializedAtNanos());
  }

  public static void main(String[] args) {
    demonstrateBrokenSingleton();
    demonstrateCorrectSingleton();
  }
}
