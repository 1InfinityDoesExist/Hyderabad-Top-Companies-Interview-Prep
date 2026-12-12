package com.codivora.education.parkinglot;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedDeque;

public final class Level {

  private final Map<VehicleType, ConcurrentLinkedDeque<ParkingSpot>> freeSpots =
      new EnumMap<>(VehicleType.class);

  public Level(Map<VehicleType, List<ParkingSpot>> spotsByType) {
    for (var entry : spotsByType.entrySet()) {
      freeSpots.put(entry.getKey(), new ConcurrentLinkedDeque<>(entry.getValue()));
    }
  }

  public Optional<ParkingSpot> allocate(VehicleType type) {
    return Optional.ofNullable(freeSpots.get(type)).map(ConcurrentLinkedDeque::poll);
  }

  public void release(ParkingSpot spot) {
    freeSpots.get(spot.type()).addFirst(spot);
  }

  public int freeCount(VehicleType type) {
    return Optional.ofNullable(freeSpots.get(type)).map(ConcurrentLinkedDeque::size).orElse(0);
  }
}
