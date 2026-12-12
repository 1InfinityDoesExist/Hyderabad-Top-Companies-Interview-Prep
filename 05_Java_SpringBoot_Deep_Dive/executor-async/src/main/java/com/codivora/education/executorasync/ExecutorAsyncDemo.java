package com.codivora.education.executorasync;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class ExecutorAsyncDemo {

  private static final long USER_ID = 4210L;

  private ExecutorAsyncDemo() {}

  public static void main(String[] args) throws InterruptedException {
    printExecuteVersusSubmit();
    printCompletableFuturePipeline();
  }

  private static void printExecuteVersusSubmit() throws InterruptedException {
    System.out.println("=== 1. execute() shouts, submit() swallows ===");
    AtomicReference<Throwable> uncaught = new AtomicReference<>();
    ThreadFactory factory =
        runnable -> {
          Thread thread = new Thread(runnable, "worker");
          thread.setUncaughtExceptionHandler((failed, error) -> uncaught.set(error));
          return thread;
        };
    ExecutorService pool = Executors.newFixedThreadPool(2, factory);
    Runnable exploding =
        () -> {
          throw new IllegalStateException("payment gateway timed out");
        };

    pool.execute(exploding);
    Thread.sleep(200);
    System.out.printf("  after execute(): uncaught handler saw -> %s%n", describe(uncaught.get()));

    uncaught.set(null);
    Future<?> future = pool.submit(exploding);
    Thread.sleep(200);
    System.out.printf("  after submit() : uncaught handler saw -> %s%n", describe(uncaught.get()));
    System.out.printf(
        "  future.isDone()=%s, future.isCancelled()=%s%n", future.isDone(), future.isCancelled());
    System.out.println("  nothing was logged, nothing crashed, the thread was not replaced.");
    System.out.println("  the exception is sitting inside the Future and only surfaces on get():");
    try {
      future.get();
      System.out.println("  future.get() returned normally (unexpected)");
    } catch (ExecutionException wrapped) {
      System.out.printf(
          "  future.get() threw ExecutionException, cause = %s%n", describe(wrapped.getCause()));
    }
    System.out.println("  this is the production trap: submit() a fire-and-forget task, never");
    System.out.println("  call get(), and every failure is silently discarded. Either use");
    System.out.println("  execute() for fire-and-forget, or always consume the Future.");
    pool.shutdown();
    pool.awaitTermination(2, TimeUnit.SECONDS);
    System.out.println();
  }

  private static void printCompletableFuturePipeline() throws InterruptedException {
    System.out.println("=== 2. CompletableFuture: 3 services, one wall clock ===");
    ExecutorService pool = Executors.newFixedThreadPool(4);
    DashboardLoader healthy = new DashboardLoader(pool, true);

    long sequentialStart = System.currentTimeMillis();
    DashboardView sequential = healthy.loadDashboardSequentially(USER_ID);
    long sequentialMillis = System.currentTimeMillis() - sequentialStart;

    long parallelStart = System.currentTimeMillis();
    DashboardView parallel = healthy.loadDashboard(USER_ID);
    long parallelMillis = System.currentTimeMillis() - parallelStart;

    System.out.printf("  service latencies: profile 300 ms, orders 500 ms, picks 400 ms%n");
    System.out.printf(
        "  sequential : %4d ms  (sum of all three  = %d ms)%n",
        sequentialMillis, healthy.totalServiceMillis());
    System.out.printf(
        "  parallel   : %4d ms  (slowest single one = %d ms)%n",
        parallelMillis, healthy.slowestServiceMillis());
    System.out.printf("  speedup    : %.2fx%n", (double) sequentialMillis / parallelMillis);
    System.out.printf("  same result? %s%n", sequential.equals(parallel));
    System.out.println();

    System.out.println("  now with the recommendation service down (.exceptionally fallback):");
    DashboardLoader degraded = new DashboardLoader(pool, false);
    long degradedStart = System.currentTimeMillis();
    DashboardView view = degraded.loadDashboard(USER_ID);
    long degradedMillis = System.currentTimeMillis() - degradedStart;
    System.out.printf("    profile : %s%n", view.profile());
    System.out.printf("    orders  : %s%n", view.recentOrders());
    System.out.printf("    picks   : %s   <- degraded, not failed%n", view.picks());
    System.out.printf("    elapsed : %d ms%n", degradedMillis);
    System.out.println("  supplyAsync starts all three immediately; thenCombine only joins the");
    System.out.println("  results. Without .exceptionally, join() would have thrown a");
    System.out.println("  CompletionException and taken the whole dashboard down with one");
    System.out.println("  non-critical service.");
    pool.shutdown();
    pool.awaitTermination(2, TimeUnit.SECONDS);
  }

  private static String describe(Throwable error) {
    return error == null
        ? "NOTHING (silently swallowed)"
        : error.getClass().getSimpleName() + ": " + error.getMessage();
  }
}
