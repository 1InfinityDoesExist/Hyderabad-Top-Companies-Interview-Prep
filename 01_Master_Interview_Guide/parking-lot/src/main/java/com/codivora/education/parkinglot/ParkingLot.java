package com.codivora.education.parkinglot;

import java.util.List;
import java.util.Optional;

public final class ParkingLot {

  private final List<Level> levels;

  public ParkingLot(List<Level> levels) {
    this.levels = levels;
  }

  public Optional<ParkingSpot> findAndAllocateSpot(VehicleType type) {
    return levels.stream()
        .map(level -> level.allocateSpot(type))
        .filter(Optional::isPresent)
        .map(Optional::get)
        .findFirst();
  }

  public void releaseSpot(Level level, ParkingSpot spot) {
    level.releaseSpot(spot);
  }
}
