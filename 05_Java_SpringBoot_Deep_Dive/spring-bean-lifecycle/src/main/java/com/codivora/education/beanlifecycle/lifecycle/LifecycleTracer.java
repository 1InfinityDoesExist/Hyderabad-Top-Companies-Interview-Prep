package com.codivora.education.beanlifecycle.lifecycle;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LifecycleTracer {

  private static final Logger log = LoggerFactory.getLogger(LifecycleTracer.class);
  private static final List<String> STEPS = new CopyOnWriteArrayList<>();
  private static final AtomicInteger SEQUENCE = new AtomicInteger();

  private LifecycleTracer() {}

  public static void record(String step) {
    String entry = SEQUENCE.incrementAndGet() + ". " + step;
    STEPS.add(entry);
    log.info("LIFECYCLE {}", entry);
  }

  public static List<String> steps() {
    return List.copyOf(STEPS);
  }
}
