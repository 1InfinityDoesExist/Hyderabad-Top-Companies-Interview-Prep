# double-checked-locking-singleton

Two side-by-side lazy-singleton implementations that look identical except for one keyword —
`volatile` on the instance field — so the interview answer to "why does DCL need volatile" can
point at real code instead of hand-waving.

## Key classes

- `BrokenDclSingleton` — classic double-checked locking with a plain, non-`volatile`
  `private static BrokenDclSingleton instance`.
- `CorrectDclSingleton` — byte-for-byte identical except `private static volatile
  CorrectDclSingleton instance`.
- Both constructors do real initialization work (three fields: `configName`,
  `connectionPoolSize`, `initializedAtNanos`) so there is something meaningful that could be
  observed half-set if the reference were published too early.
- `DoubleCheckedLockingDemo` — `main()` calls `getInstance()` twice on each type, confirms both
  calls return the identical reference, and prints all three fields. Single-threaded, this
  always works correctly for *both* versions — the bug in the broken version is a data race
  that requires specific multi-core timing and JIT reordering to manifest, so it cannot be
  forced reliably in a short demo. The value of this module is having both versions side by
  side with the reasoning below, not a flaky "watch it fail" test.

## Why the broken version is broken (in theory)

`instance = new BrokenDclSingleton()` is not a single atomic step. Conceptually the JVM does:

1. Allocate memory for the new object.
2. Run the constructor, writing `configName`, `connectionPoolSize`, and `initializedAtNanos`
   into that memory.
3. Assign the object's address to the `instance` variable.

Without a `volatile` field (or any other happens-before edge), the Java Memory Model allows the
compiler and CPU to reorder step 2 and step 3 for performance, *as long as single-threaded
behavior of the constructing thread is unaffected*. A second thread running `getInstance()`
concurrently only synchronizes if it takes the `synchronized` block — but the whole point of
DCL is the **first**, unsynchronized `if (instance == null)` check. If the reorder happens, that
first check can observe `instance` already non-null (step 3 completed) while some or all of the
constructor's field writes (step 2) have not yet become visible to that thread. The second
thread then returns a reference to a **partially constructed object** — one or more fields could
still read as `0`/`null`, the type's default value, instead of the value the constructor set.

## How `volatile` fixes it

A write to a `volatile` field can never be reordered with any write that precedes it in program
order (the JMM's happens-before rule for volatile writes), and a read of a `volatile` field is
guaranteed to see every write that happened-before the write it observes. So when the
constructing thread writes `instance = new CorrectDclSingleton()`, all three constructor field
writes are guaranteed to be visible to any other thread that subsequently reads a non-null
`instance` — there is no window where the reference is visible before the fields it points to
are fully initialized. This is precisely the JSR-133 fix that made double-checked locking safe
again in Java 5+ (it was broken under the pre-Java-5 memory model even with `volatile`).

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.dclsingleton.DoubleCheckedLockingDemo
```
