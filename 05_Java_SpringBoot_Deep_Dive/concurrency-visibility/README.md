# concurrency-visibility

Companion code for the "Java Memory Model / volatile" chapter. It separates the two things people
conflate: **visibility** (will another thread ever see my write?) and **atomicity** (can my
read-modify-write be interleaved?). `volatile` gives the first and not the second.

## Key classes

### `VisibilityDemo`
The book's class. Every worker thread does all three increments in the same loop body:

```java
volatileCounter++;                                  // volatile int
atomicCounter.incrementAndGet();                    // AtomicInteger
synchronized (this) { guardedCounter++; }           // plain int under a lock
```

Threads are released together through a start latch so the contention is real rather than
staggered. It then prints expected vs all three actuals.

`volatileCounter++` compiles to `getfield / iadd / putfield`. Two threads can read `41`, both add
one, both write `42`. `volatile` made the write visible; it never made the sequence indivisible.

### `FlagVisibility`
The case `volatile` actually exists for. A spinner thread loops on a stop flag while the main
thread flips it. `spinOnVolatileFlag` and `spinOnPlainFlag` are byte-for-byte identical except for
the keyword. Both spinners are daemon threads with a bounded `join`, so the demo cannot hang.

### `ConfigHolder` / `BrokenConfigHolder`
The book's double-checked-locking singleton, and the same class with the `volatile` removed. Both
count constructions in a static `AtomicInteger` so the demo can prove how many instances were
built.

## Observed output

```
=== 1. volatile does NOT make ++ atomic (8 threads x 50,000) ===
  expected      : 400,000
  volatile      : 394,760   <- WRONG, ++ is read-modify-write (lost 5,240)
  atomic        : 400,000
  synchronized  : 400,000

=== 2. What volatile IS for: publishing a stop flag ===
  volatile boolean stop -> stopped after 1 ms (827,146,178 spins)
  plain    boolean stop -> STILL SPINNING after 2000 ms - never saw the write

=== 3. Double-checked locking, with and without volatile ===
  single-threaded constructions: volatile=1, non-volatile=1
  64 racing threads -> distinct instances: volatile=1, non-volatile=1
```

## What each section proves — and what it does not

**Section 1 is deterministic in shape, not in value.** The volatile counter is always short; how
short varies per run and per machine (5,240 lost on the reference run, but tens of thousands is
equally normal). Atomic and synchronized hit 400,000 exactly, every time. If you ever see the
volatile counter reach 400,000, that is scheduling luck on a lightly loaded box — increase
`THREADS` or `INCREMENTS_EACH` and it will drift again.

**Section 2 reproduced on the reference JVM but is JIT-dependent.** With the plain flag, C2 is
permitted to hoist the field read out of the loop and spin on a register forever, and on the
reference run it did exactly that — the spinner was still alive after 2 seconds while the volatile
version stopped in 1 ms. On a JVM that has not tiered up to C2 (short run, `-Xint`, `-XX:TieredStopAtLevel=1`)
the plain read may happen to be re-fetched and the loop will exit. The demo detects which happened
and prints the honest explanation either way. **Neither outcome makes the plain flag correct** —
it is unspecified behaviour that happens to work sometimes.

**Section 3 cannot prove its point, and says so.** The bug `volatile` prevents in double-checked
locking is *unsafe publication*: without it, the JMM permits `instance = new ConfigHolder()` to
make the reference visible **before** the constructor's writes to `settings` are visible, so a
second thread passing the first (unsynchronized) null check can return an object whose fields are
still default. Whether the JIT and the CPU actually reorder that way depends on tier, field layout
and memory model — on x86 in particular, stores are not reordered with other stores, so the window
essentially never opens. The demo therefore races 64 threads through both versions and reports what
really happened: **both produce exactly one instance**. That is not evidence the broken version is
safe; it is evidence the failure is rare, which is precisely what makes it dangerous. The `volatile`
is what turns "usually fine" into "guaranteed", and it costs nothing on the fast path because the
read is only a load barrier.

If you want a version that is safe without reasoning about any of this, use the initialization-on-
demand holder idiom (a static nested class), where the JVM's class-initialization lock does the
work. The book covers DCL because it is what interviewers ask about.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.concurrencyvisibility.ConcurrencyVisibilityDemo
```

Takes about 3 seconds: ~1s of contention in section 1, a 200 ms spin plus up to a 2 s bounded wait
in section 2, and the singleton race in section 3.
