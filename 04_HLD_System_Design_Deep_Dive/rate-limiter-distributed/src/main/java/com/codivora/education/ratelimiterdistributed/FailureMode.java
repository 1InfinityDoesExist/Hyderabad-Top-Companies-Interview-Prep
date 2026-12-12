package com.codivora.education.ratelimiterdistributed;

public enum FailureMode {
  FAIL_OPEN(true),
  FAIL_CLOSED(false);

  private final boolean admitOnStoreFailure;

  FailureMode(boolean admitOnStoreFailure) {
    this.admitOnStoreFailure = admitOnStoreFailure;
  }

  public boolean admitOnStoreFailure() {
    return admitOnStoreFailure;
  }
}
