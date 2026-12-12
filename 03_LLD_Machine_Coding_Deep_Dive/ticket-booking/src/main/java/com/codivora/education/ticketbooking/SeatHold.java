package com.codivora.education.ticketbooking;

import java.time.Instant;

public final class SeatHold {

  private final String userId;
  private final Instant expiresAt;

  public SeatHold(String userId, Instant expiresAt) {
    this.userId = userId;
    this.expiresAt = expiresAt;
  }

  public boolean isExpired() {
    return Instant.now().isAfter(expiresAt);
  }

  public String userId() {
    return userId;
  }

  public Instant expiresAt() {
    return expiresAt;
  }
}
