package com.codivora.education.producerconsumer;

public record PipelineResult(
    String strategy,
    int produced,
    int consumed,
    long checksum,
    long expectedChecksum,
    int maxObservedSize,
    int capacity,
    long elapsedMillis) {

  public boolean lostNothing() {
    return produced == consumed && checksum == expectedChecksum;
  }
}
