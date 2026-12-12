package com.codivora.education.concurrencyvisibility;

public record SpinOutcome(boolean noticedTheFlag, long waitedMillis, long iterations) {

  public String describe() {
    return noticedTheFlag
        ? String.format("stopped after %d ms (%,d spins)", waitedMillis, iterations)
        : String.format("STILL SPINNING after %d ms - never saw the write", waitedMillis);
  }
}
