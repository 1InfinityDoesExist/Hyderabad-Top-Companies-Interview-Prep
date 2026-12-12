package com.codivora.education.cachestrategies;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public final class WriteBehindCache implements AutoCloseable {

  private final Map<String, String> cache = new ConcurrentHashMap<>();
  private final BlockingQueue<String> dirtyKeys = new LinkedBlockingQueue<>();
  private final BackingStore store;
  private final ExecutorService flusher =
      Executors.newSingleThreadExecutor(WriteBehindCache::flusherThread);
  private volatile boolean accepting = true;

  public WriteBehindCache(BackingStore store) {
    this.store = store;
    flusher.execute(this::drainDirtyKeys);
  }

  public void put(String key, String value) {
    cache.put(key, value);
    dirtyKeys.offer(key);
  }

  public Optional<String> get(String key) {
    return Optional.ofNullable(cache.get(key));
  }

  public int pendingWrites() {
    return dirtyKeys.size();
  }

  @Override
  public void close() {
    accepting = false;
    flusher.shutdown();
    try {
      if (!flusher.awaitTermination(10, TimeUnit.SECONDS)) {
        flusher.shutdownNow();
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      flusher.shutdownNow();
    }
  }

  private void drainDirtyKeys() {
    while (accepting || !dirtyKeys.isEmpty()) {
      try {
        String key = dirtyKeys.poll(20, TimeUnit.MILLISECONDS);
        if (key != null) {
          store.write(key, cache.get(key));
        }
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        return;
      }
    }
  }

  private static Thread flusherThread(Runnable task) {
    Thread thread = new Thread(task, "write-behind-flusher");
    thread.setDaemon(true);
    return thread;
  }
}
