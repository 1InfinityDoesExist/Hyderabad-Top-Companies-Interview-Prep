# deadlock-lock-ordering

Shows a classic two-lock deadlock happening reliably, and the same code fixed by enforcing a
consistent global lock acquisition order.

## Key class

- `DeadlockDemo.acquireBothLocks(first, second, label)` — synchronizes on `first`, sleeps for
  `RACE_WINDOW_MILLIS` (200ms) to widen the race window, then synchronizes on `second`. The
  sleep is what makes the deadlock reliable in a short demo: it guarantees both threads have
  time to grab their first lock before either attempts its second lock.
- **`runDeadlockingScenario()`** — `thread-1` calls `acquireBothLocks(lockA, lockB, ...)` (order
  A then B) while `thread-2` calls `acquireBothLocks(lockB, lockA, ...)` (order B then A) on the
  *same* two lock objects. Each thread grabs its first lock, sleeps, then blocks forever waiting
  for the other thread's lock — a textbook circular-wait deadlock. `main()` never blocks forever
  itself: it calls `join(2000)` on each thread, a **bounded wait**. If either thread is still
  `isAlive()` after the timeout, the demo prints `"deadlock detected, timed out waiting for
  threads to finish"` instead of hanging. Both deadlocking threads are created as **daemon
  threads**, so even though they never actually finish (they stay blocked on each other's lock
  forever), the JVM can still exit normally once `main()` returns — a non-daemon thread stuck in
  a deadlock would otherwise keep the whole process alive indefinitely.
- **`runFixedScenario()`** — both threads call `acquireBothLocks(lockA, lockB, ...)` in the
  *identical* order (always A before B). With a consistent global lock order, circular wait is
  structurally impossible: whichever thread gets `lockA` first will always be the one able to
  proceed to `lockB` (the other thread simply blocks on `lockA` until the first thread finishes
  and releases both locks), so both threads always complete. The demo prints confirmation that
  both finished.

## The deadlock condition (all four must hold; breaking any one prevents it)

1. Mutual exclusion — each lock can be held by only one thread at a time.
2. Hold-and-wait — a thread holds one lock while waiting for another.
3. No preemption — a lock can't be forcibly taken away from the thread holding it.
4. Circular wait — thread-1 waits on a lock thread-2 holds, and vice versa.

The fix in `runFixedScenario()` eliminates condition 4 (circular wait) by making every thread
request locks in the same total order, which is the standard, cheapest real-world fix for this
class of bug (the alternative — `tryLock` with a timeout and backoff — trades deadlock-freedom
for the possibility of livelock and is not shown here).

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.deadlock.DeadlockDemo
```

Scenario A should reliably print the timeout/deadlock-detected message; scenario B should
reliably print the success message. Total runtime is a few seconds (bounded by the two
`join` timeouts), never indefinite.
