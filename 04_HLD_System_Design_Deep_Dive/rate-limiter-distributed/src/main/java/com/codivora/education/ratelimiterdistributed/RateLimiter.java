package com.codivora.education.ratelimiterdistributed;

public interface RateLimiter {

  boolean allow(String clientId);

  String describe();
}
