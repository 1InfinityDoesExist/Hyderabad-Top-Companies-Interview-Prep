package com.codivora.education.splitwise;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

public final class ExpenseLedger {

  private final Map<String, BigDecimal> balances = new ConcurrentHashMap<>();

  public synchronized void recordExpense(
      String paidBy, BigDecimal totalAmount, Map<String, BigDecimal> shares) {
    balances.merge(paidBy, totalAmount, BigDecimal::add);
    for (var entry : shares.entrySet()) {
      balances.merge(entry.getKey(), entry.getValue().negate(), BigDecimal::add);
    }
  }

  public List<String> simplifiedSettlements() {
    PriorityQueue<Map.Entry<String, BigDecimal>> creditors =
        new PriorityQueue<>((a, b) -> b.getValue().compareTo(a.getValue()));
    PriorityQueue<Map.Entry<String, BigDecimal>> debtors =
        new PriorityQueue<>((a, b) -> a.getValue().compareTo(b.getValue()));
    for (var e : balances.entrySet()) {
      if (e.getValue().signum() > 0) {
        creditors.add(e);
      } else if (e.getValue().signum() < 0) {
        debtors.add(e);
      }
    }
    List<String> settlements = new ArrayList<>();
    while (!creditors.isEmpty() && !debtors.isEmpty()) {
      var creditor = creditors.poll();
      var debtor = debtors.poll();
      BigDecimal amount = creditor.getValue().min(debtor.getValue().negate());
      settlements.add(debtor.getKey() + " pays " + creditor.getKey() + " " + amount);
      BigDecimal creditorRemaining = creditor.getValue().subtract(amount);
      BigDecimal debtorRemaining = debtor.getValue().add(amount);
      if (creditorRemaining.signum() > 0) {
        creditors.add(Map.entry(creditor.getKey(), creditorRemaining));
      }
      if (debtorRemaining.signum() < 0) {
        debtors.add(Map.entry(debtor.getKey(), debtorRemaining));
      }
    }
    return settlements;
  }

  public Map<String, BigDecimal> balances() {
    return new TreeMap<>(balances);
  }
}
