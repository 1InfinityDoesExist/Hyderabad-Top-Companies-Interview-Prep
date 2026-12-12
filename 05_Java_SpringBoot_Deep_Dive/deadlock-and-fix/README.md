# deadlock-and-fix

Companion code for the "Deadlock" chapter. It reliably deadlocks two threads, has the **JVM itself**
confirm the deadlock via `ThreadMXBean`, and then fixes it two different ways — without the demo
ever hanging.

## Key class: `DeadlockDemo`

### `deadlockingTransfer()`
The book's method. `lockA` then `lockB` on one thread, `lockB` then `lockA` on the other, with a
50 ms sleep between the two acquisitions. That sleep is what makes it deterministic: both threads
are guaranteed to hold their first lock before either asks for its second, so the circular wait
forms every run.

Two details keep the demo usable:

- `one.join(1000)` / `two.join(1000)` — the main thread waits with a **timeout**, so a real
  deadlock produces `DEADLOCK detected (timed out)` instead of a hung process.
- both workers are **daemon** threads — they stay blocked forever, but the JVM still exits when
  main returns.

The demo then calls `ThreadMXBean.findDeadlockedThreads()`, which reports the two thread ids and
the monitors they are blocked on. This is not the demo asserting a deadlock; it is the JVM's own
deadlock detector agreeing. The same call is what a `jstack` "Found one Java-level deadlock" banner
is built on.

### `orderedTransfer(first, second)`
The book's fix. Both locks are sorted by `System.identityHashCode` before acquisition, so the order
comes from the **locks**, not from the caller. `orderedTransfer(a, b)` and `orderedTransfer(b, a)`
take exactly the same path. With no way to build a cycle, deadlock is impossible rather than
unlikely.

Caveat printed by the demo and worth repeating: identity hash codes are not stable across JVM runs
and can collide. Production code orders by a stable business key — account id, user id, primary
key — which gives the same guarantee and is reproducible.

### `tryLockTransfer(lockTimeoutMillis)`
The added third variant, using `ReentrantLock.tryLock(timeout, TimeUnit)`. The two threads still
acquire in opposite order, but a thread that cannot get its second lock within the timeout
**releases the first** and retries after a short randomised backoff (up to 4 attempts). Every
acquisition is in a `try/finally`, so no path leaks a lock.

This does not prevent the cycle — it prevents the cycle from *persisting*. Holding a lock becomes
time-bounded, which removes the "no preemption" condition.

## Observed output

```
=== 1. Two locks, two threads, opposite order ===
    thread one holds lockA, wants lockB
    thread two holds lockB, wants lockA
    DEADLOCK detected (timed out)
  deadlocked? true
  ThreadMXBean.findDeadlockedThreads(): [20, 21] -> [Thread-0 blocked on java.lang.Object@7cca494b,
                                                     Thread-1 blocked on java.lang.Object@723279cf]

=== 2. Fix one: global lock ordering ===
  caller asks for (lockA, lockB):  completed under global lock ordering
  caller asks for (lockB, lockA):  completed under global lock ordering

=== 3. Fix two: ReentrantLock.tryLock with a timeout ===
    thread one attempt 1: second lock timed out, releasing the first
    thread two attempt 1: second lock timed out, releasing the first
    thread two attempt 2: second lock timed out, releasing the first
    thread one completed on attempt 2
    thread two completed on attempt 3
  completed=2  abandoned attempts=3  still stuck=false
```

## Edge cases demonstrated

- **The demo cannot hang.** Bounded `join`, daemon workers, and a bounded retry count in the
  tryLock variant.
- **Deadlock is confirmed by the platform**, not inferred from a timeout alone.
- **`tryLock` output is non-deterministic in detail.** Which thread wins, and how many attempts it
  takes, changes run to run — that is the point of the randomised backoff, and without it two
  threads can livelock by retrying in lockstep forever. What is stable is `completed=2` and
  `stillStuck=false`.
- **`orderedTransfer` is called with the arguments in both orders** to prove the normalisation
  actually happens, rather than the demo quietly always passing them pre-sorted.
- **Lock release on every path** — the `tryLock` variant releases the first lock in a `finally`
  even when the second acquisition times out. Forgetting that turns a recoverable timeout into a
  permanently held lock.

## The four conditions

Deadlock requires all four simultaneously: mutual exclusion, hold-and-wait, no preemption, and
circular wait. Section 2 removes circular wait; section 3 removes no-preemption. Breaking any one
is sufficient, which is why there is no single "correct" fix — only the one that fits how much of
the call graph you control.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.deadlockfix.DeadlockFixDemo
```

Takes about 2 seconds: 1 s of bounded waiting on the deadlock, then the two fixes.
