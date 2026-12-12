package com.codivora.education.splitwise;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public final class SplitwiseDemo {

  private SplitwiseDemo() {}

  public static void main(String[] args) {
    SplitStrategy equalSplit = new EqualSplitStrategy();
    ExpenseLedger ledger = new ExpenseLedger();

    System.out.println("=== Recording expenses (" + SplitType.EQUAL + " split) ===");
    int rawIous =
        record(
                ledger,
                equalSplit,
                "Asha",
                new BigDecimal("1200.00"),
                List.of("Asha", "Bilal", "Chitra", "Dev"),
                "dinner")
            + record(
                ledger,
                equalSplit,
                "Bilal",
                new BigDecimal("900.00"),
                List.of("Bilal", "Chitra", "Dev"),
                "airport cab")
            + record(
                ledger,
                equalSplit,
                "Chitra",
                new BigDecimal("600.00"),
                List.of("Asha", "Chitra", "Dev"),
                "groceries");

    System.out.println();
    System.out.println("=== Net balances (positive = owed money) ===");
    ledger
        .balances()
        .forEach((person, amount) -> System.out.println("  " + person + " : " + amount));
    System.out.println("  sum = " + sum(ledger));

    System.out.println();
    System.out.println("=== Minimised settlements ===");
    List<String> settlements = ledger.simplifiedSettlements();
    settlements.forEach(s -> System.out.println("  " + s));
    System.out.println(
        "  "
            + rawIous
            + " raw IOUs across 3 expenses collapse into "
            + settlements.size()
            + " transfers");

    System.out.println();
    System.out.println("=== Edge case: an amount that does not divide evenly ===");
    ExpenseLedger uneven = new ExpenseLedger();
    Map<String, BigDecimal> shares =
        equalSplit.computeShares(
            new BigDecimal("100.00"), List.of("Asha", "Bilal", "Chitra"), Map.of());
    System.out.println("  100.00 split three ways -> " + shares);
    uneven.recordExpense("Asha", new BigDecimal("100.00"), shares);
    System.out.println("  balances " + uneven.balances());
    System.out.println("  residue  " + sum(uneven) + " (HALF_UP rounding, never silently dropped)");
    uneven.simplifiedSettlements().forEach(s -> System.out.println("  " + s));
  }

  private static int record(
      ExpenseLedger ledger,
      SplitStrategy strategy,
      String paidBy,
      BigDecimal total,
      List<String> participants,
      String label) {
    Map<String, BigDecimal> shares = strategy.computeShares(total, participants, Map.of());
    ledger.recordExpense(paidBy, total, shares);
    System.out.println(paidBy + " paid " + total + " for " + label + " -> shares " + shares);
    return (int) shares.keySet().stream().filter(person -> !person.equals(paidBy)).count();
  }

  private static BigDecimal sum(ExpenseLedger ledger) {
    return ledger.balances().values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
  }
}
