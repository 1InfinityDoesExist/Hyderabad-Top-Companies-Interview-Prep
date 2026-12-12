package com.codivora.education.resilience;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class CircuitBreaker {

  private final int failureThreshold;
  private final long openDurationMillis;
  private final AtomicInteger consecutiveFailures = new AtomicInteger();
  private final List<String> transitions = new CopyOnWriteArrayList<>();
  private volatile CircuitState state = CircuitState.CLOSED;
  private volatile long openedAt;
  private Consumer<String> transitionListener = transition -> {};

  public CircuitBreaker(int failureThreshold, long openDurationMillis) {
    this.failureThreshold = failureThreshold;
    this.openDurationMillis = openDurationMillis;
  }

  public void onTransition(Consumer<String> listener) {
    this.transitionListener = listener;
  }

  public <T> T call(Supplier<T> action, Supplier<T> fallback) {
    if (state == CircuitState.OPEN) {
      if (System.currentTimeMillis() - openedAt < openDurationMillis) {
        return fallback.get();
      }
      moveTo(CircuitState.HALF_OPEN, "open window elapsed, letting one probe through");
    }
    try {
      T result = action.get();
      if (state != CircuitState.CLOSED) {
        moveTo(CircuitState.CLOSED, "probe succeeded, circuit closed");
      }
      consecutiveFailures.set(0);
      return result;
    } catch (RuntimeException failure) {
      int failures = consecutiveFailures.incrementAndGet();
      if (failures >= failureThreshold || state == CircuitState.HALF_OPEN) {
        moveTo(CircuitState.OPEN, "failure " + failures + ": " + failure.getMessage());
        openedAt = System.currentTimeMillis();
      }
      return fallback.get();
    }
  }

  public CircuitState state() {
    return state;
  }

  public int consecutiveFailures() {
    return consecutiveFailures.get();
  }

  public List<String> transitions() {
    return List.copyOf(transitions);
  }

  private void moveTo(CircuitState next, String reason) {
    CircuitState previous = state;
    state = next;
    if (previous != next) {
      String transition = previous + " -> " + next + " (" + reason + ")";
      transitions.add(transition);
      transitionListener.accept(transition);
    }
  }
}
