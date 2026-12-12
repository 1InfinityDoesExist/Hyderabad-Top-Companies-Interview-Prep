package com.codivora.education.parkinglot;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public final class ParkingLot {

  private final List<Level> levels;
  private final FeeStrategy feeStrategy;
  private final Map<String, Ticket> activeTickets = new ConcurrentHashMap<>();
  private final AtomicLong ticketSequence = new AtomicLong();

  public ParkingLot(List<Level> levels, FeeStrategy feeStrategy) {
    this.levels = levels;
    this.feeStrategy = feeStrategy;
  }

  public Optional<Ticket> parkVehicle(Vehicle vehicle) {
    for (Level level : levels) {
      Optional<ParkingSpot> spot = level.allocate(vehicle.type());
      if (spot.isPresent()) {
        Ticket ticket =
            new Ticket("T-" + ticketSequence.incrementAndGet(), spot.get(), vehicle, Instant.now());
        activeTickets.put(ticket.spot().id(), ticket);
        return Optional.of(ticket);
      }
    }
    return Optional.empty();
  }

  public BigDecimal exitVehicle(String spotId, Level level) {
    Ticket ticket = activeTickets.remove(spotId);
    if (ticket == null) {
      throw new IllegalStateException("No active ticket for spot " + spotId);
    }
    BigDecimal fee = feeStrategy.calculate(Duration.between(ticket.entryTime(), Instant.now()));
    level.release(ticket.spot());
    return fee;
  }
}
