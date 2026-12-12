package com.codivora.education.ratelimiterdistributed;

public class SharedStoreUnavailableException extends RuntimeException {

  public SharedStoreUnavailableException(String message) {
    super(message);
  }
}
