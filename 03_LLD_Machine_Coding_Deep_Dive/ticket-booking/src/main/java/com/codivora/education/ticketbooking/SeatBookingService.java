package com.codivora.education.ticketbooking;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class SeatBookingService {

  private final Map<String, SeatHold> holds = new ConcurrentHashMap<>();
  private final Set<String> confirmedSeats = ConcurrentHashMap.newKeySet();

  public boolean tryHold(String seatId, String userId, Duration holdDuration) {
    holds.computeIfPresent(seatId, (id, existing) -> existing.isExpired() ? null : existing);
    SeatHold newHold = new SeatHold(userId, Instant.now().plus(holdDuration));
    return holds.putIfAbsent(seatId, newHold) == null;
  }

  public boolean confirmBooking(String seatId, String userId) {
    SeatHold hold = holds.get(seatId);
    if (hold == null || hold.isExpired() || !hold.userId().equals(userId)) {
      return false;
    }
    if (!confirmedSeats.add(seatId)) {
      return false;
    }
    holds.remove(seatId);
    return true;
  }

  public Optional<String> holder(String seatId) {
    return Optional.ofNullable(holds.get(seatId)).map(SeatHold::userId);
  }

  public boolean isConfirmed(String seatId) {
    return confirmedSeats.contains(seatId);
  }
}
