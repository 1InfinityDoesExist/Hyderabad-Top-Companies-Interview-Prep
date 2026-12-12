# executor-async

Companion code for the "Executors and CompletableFuture" chapter. Two things: the `submit()` vs
`execute()` trap that silently eats production exceptions, and a `CompletableFuture` fan-out whose
wall-clock time is `max(services)` instead of `sum(services)`.

## Part 1 — `execute()` shouts, `submit()` swallows

The **same** `Runnable`, the same pool, two methods:

```java
Runnable exploding = () -> { throw new IllegalStateException("payment gateway timed out"); };

pool.execute(exploding);      // -> Thread.UncaughtExceptionHandler fires
Future<?> f = pool.submit(exploding);   // -> nothing. anywhere.
```

The demo installs a `ThreadFactory` that attaches an `UncaughtExceptionHandler` recording into an
`AtomicReference`, so it can *prove* which path reached the handler:

```
after execute(): uncaught handler saw -> IllegalStateException: payment gateway timed out
after submit() : uncaught handler saw -> NOTHING (silently swallowed)
future.isDone()=true, future.isCancelled()=false
future.get() threw ExecutionException, cause = IllegalStateException: payment gateway timed out
```

**Why**: `submit()` wraps the task in a `FutureTask`, whose `run()` catches `Throwable` and stores
it as the task's outcome. The worker thread never sees an exception, so the uncaught handler is
never invoked, nothing is logged, and the thread is not replaced. The failure exists only inside
the `Future` — and if nobody calls `get()`, it is discarded when the `Future` is collected.
`future.isDone()` returns `true` for a task that threw, which is why "the future completed" is not
the same as "the work succeeded".

**The rule**: use `execute()` for genuine fire-and-forget, or `submit()` **and always consume the
`Future`**. A `@Scheduled` job or an audit write pushed through `submit()` and then ignored is the
canonical version of this bug — it fails every night and the logs stay clean.

## Part 2 — `CompletableFuture` pipeline (`DashboardLoader`)

Modelled on the book's `loadDashboard`. Three simulated services with fixed latencies: profile
300 ms, orders 500 ms, recommendations 400 ms.

```java
CompletableFuture<Profile> profile = CompletableFuture.supplyAsync(() -> fetchProfile(userId), executor);
CompletableFuture<List<String>> orders = CompletableFuture.supplyAsync(() -> recentOrders(userId), executor);
CompletableFuture<List<String>> picks  = CompletableFuture.supplyAsync(() -> recommendations(userId), executor)
    .exceptionally(error -> List.of());

return profile.thenCombine(orders, DashboardView::new)
              .thenCombine(picks, DashboardView::withRecommendations)
              .join();
```

`loadDashboardSequentially` is the same three calls written the obvious way, so the demo can time
both against each other.

Observed:

```
sequential : 1201 ms  (sum of all three  = 1200 ms)
parallel   :  502 ms  (slowest single one = 500 ms)
speedup    : 2.39x
same result? true
```

`supplyAsync` submits all three **immediately** — the parallelism happens at construction, not at
`thenCombine`. `thenCombine` only describes how to join results that are already in flight. Move a
`supplyAsync` after a `join()` and you silently serialise the whole pipeline.

### Degraded mode

With the recommendation service forced to fail:

```
recommendation service failed (recommendation-service 503) -> empty fallback
picks   : []   <- degraded, not failed
elapsed : 500 ms
```

`.exceptionally` is attached to the **picks stage only**, so one non-critical dependency degrades
to an empty list instead of taking the dashboard down. Without it, `join()` would throw a
`CompletionException` and the user would see a 500 because the recommendation carousel was
unavailable.

## Edge cases demonstrated

- **`isDone()` is true for a failed task** — completion and success are different questions.
- **A pool with its own `ThreadFactory`** is what makes the uncaught handler observable at all; the
  default factory installs no handler, so `execute()` failures print a stack trace to stderr from
  the thread group and are easy to miss in a busy log.
- **The explicit `Executor` argument** to `supplyAsync`. Without it, work runs on the common
  `ForkJoinPool`, which is sized for CPU work and is shared with parallel streams — blocking I/O
  there starves everything else in the JVM.
- **Fallback placement matters.** `.exceptionally` on the composed future would also swallow a
  profile or orders failure; attaching it to the single optional stage keeps the critical
  dependencies fail-fast.
- **Timing is measured, not asserted.** Values drift a few milliseconds run to run; the shape
  (~1200 vs ~500) is what is being demonstrated.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.executorasync.ExecutorAsyncDemo
```

Takes about 2.6 seconds — almost all of it simulated service latency.
