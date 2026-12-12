# splitwise

Companion code for Chapter 7, "Design Splitwise". The give-away answer stores a graph of "who
owes whom" per expense and then tries to walk it. The good answer stores **one net balance per
person** and derives the transfers on demand. Everything interesting in this module follows from
that one modelling choice.

## Key classes

### `SplitType`
`EQUAL`, `EXACT`, `PERCENT`. An enum, because the set of split modes is closed and it is what a
factory would switch on to pick a `SplitStrategy`.

### `SplitStrategy` / `EqualSplitStrategy`
`computeShares(total, participants, shareInputs)` returns "who owes what" for one expense. The
`shareInputs` parameter looks redundant for an equal split — it is unused there — but it is what
lets `ExactSplitStrategy` (per-person amounts) and `PercentSplitStrategy` (per-person
percentages) implement the *same* interface. Uniform signature, no `instanceof` at the call site.

`EqualSplitStrategy` divides with `RoundingMode.HALF_UP` at 2 decimal places. `BigDecimal`, never
`double`: money in binary floating point produces `0.30000000000000004`, and a ledger that
disagrees with itself by 4e-17 is a ledger nobody trusts. `divide` on `BigDecimal` also *throws*
`ArithmeticException` if you omit the scale and rounding mode for a non-terminating quotient —
being forced to state the rounding policy is a feature.

### `ExpenseLedger`
Holds `Map<String, BigDecimal> balances` — positive means the group owes you, negative means you
owe the group. That is the entire data model. Individual expenses are folded in and forgotten.

`recordExpense` credits the payer the full amount and debits each participant their share, using
`merge(key, delta, BigDecimal::add)` so a first-time participant is inserted and an existing one
accumulates, with no null check. The method is `synchronized` because one expense is *many* map
updates and a reader must not observe a half-applied expense (payer credited, participants not
yet debited).

`simplifiedSettlements` is the interesting algorithm. Two heaps:

```java
PriorityQueue<Map.Entry<String, BigDecimal>> creditors =
    new PriorityQueue<>((a, b) -> b.getValue().compareTo(a.getValue()));
PriorityQueue<Map.Entry<String, BigDecimal>> debtors =
    new PriorityQueue<>((a, b) -> a.getValue().compareTo(b.getValue()));
```

The largest creditor and the largest debtor are repeatedly matched, and the transfer amount is
`min(creditorBalance, -debtorBalance)`. Whichever side is not fully cleared goes back into its
heap with the remainder. Greedily settling the biggest pair first guarantees that **at least one
person is fully zeroed out on every iteration**, so at most `n - 1` transfers are ever emitted
for `n` people — and usually far fewer than the raw IOU count.

Note this is the classic greedy heuristic, not a proven optimum (minimum-cash-flow is NP-hard in
general); it is the right answer for an interview because it is O(n log n), obviously correct in
its bound, and explainable in one sentence.

## Patterns used

- **Strategy** — `SplitStrategy` for the split rule.
- **Net-balance ledger** — collapse the debt graph to one number per person at write time.
- **Greedy matching with two priority queues** — largest creditor against largest debtor.
- **`BigDecimal` with an explicit `RoundingMode`** — no binary floating point anywhere near
  money.

## Edge cases demonstrated

1. **Payer is also a participant** — Asha pays 1200 and owes 300 of it, netting +900 before the
   later expenses adjust her.
2. **Overlapping, differently-sized groups** — the cab is split three ways, the groceries a
   different three ways; the ledger does not care.
3. **Balances always sum to zero** — printed as `sum = 0.00`, the invariant that catches most
   ledger bugs.
4. **Debt minimisation** — 7 raw IOUs across 3 expenses collapse to 3 transfers, and `Dev` pays
   two different people because his debt exceeds any single creditor's credit.
5. **Rounding residue** — 100.00 split three ways gives 33.33 each, so the payer is left +66.67
   against -33.33 twice and the ledger sums to `0.01` rather than `0.00`. The demo prints it
   instead of hiding it: this is exactly the penny-allocation problem a follow-up question will
   ask about.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.splitwise.SplitwiseDemo
```

`SplitwiseDemo` records three expenses across four people, prints the per-person shares and net
balances, prints the minimised settlement list, then runs a second tiny ledger to expose the
rounding residue.
