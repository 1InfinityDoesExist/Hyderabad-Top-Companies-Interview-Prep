# string-immutability

Demonstrates why `String` is immutable in Java and what that costs/buys you, backed by a
runnable `main()` in `StringImmutabilityDemo`.

## What it demonstrates

- **String pool identity**: two literals `"hello"` and `"hello"` refer to the *same* interned
  object (`a == b` is `true`), because the compiler resolves string literals to entries in the
  JVM's string pool instead of allocating a new object each time. `new String("hello")` forces a
  fresh heap allocation, so `a == c` is `false` even though the characters are identical.
  `.equals()` always compares content, so it is `true` in every case. Calling `c.intern()` looks
  the content up in the pool and returns the *same* reference as the literal `a`.
- **Concatenation never mutates the original**: `String.concat()` and the `+` operator both
  return a *new* `String` instance; the receiver/operands are left untouched. The demo prints
  `original` again after both operations to prove it is unchanged — this is the direct,
  observable consequence of immutability.
- **Why naive `+=` in a loop is O(n^2)**: each `result += "x"` allocates an entirely new backing
  `char[]`/byte[] and copies every character accumulated so far, plus the new character, into it.
  Over `n` iterations that is `1 + 2 + ... + n` character copies, i.e. `O(n^2)` total work.
  `StringBuilder` keeps one mutable, amortized-doubling backing array and appends in `O(1)`
  amortized time per call, i.e. `O(n)` total. The demo times both across the same 20,000
  iterations and prints elapsed nanoseconds for each so the gap is directly visible in the
  output (`StringBuilder` should be dramatically faster).

## Key class

- `StringImmutabilityDemo` — no fields, pure static demonstration methods, `main()` runs all
  three demonstrations in sequence.

## Edge cases covered

- Literal-vs-`new` identity divergence and how `.intern()` closes the gap.
- Confirming immutability is observable (original string is inspected *after* the mutating-looking
  calls, not just asserted).

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.stringimmutability.StringImmutabilityDemo
```
