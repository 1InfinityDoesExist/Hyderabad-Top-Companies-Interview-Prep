package com.codivora.education.parkinglot;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class Level {

  private final String levelId;
  private final Map<VehicleType, Deque<ParkingSpot>> freeSpotsByType;

  public Level(String levelId, List<ParkingSpot> spots) {
    this.levelId = levelId;
    this.freeSpotsByType = new EnumMap<>(VehicleType.class);
    Arrays.stream(VehicleType.values())
        .forEach(type -> freeSpotsByType.put(type, new ArrayDeque<>()));
    spots.forEach(spot -> freeSpotsByType.get(spot.getType()).push(spot));
  }

  public String getLevelId() {
    return levelId;
  }

  public Optional<ParkingSpot> allocateSpot(VehicleType type) {
    Deque<ParkingSpot> pool = freeSpotsByType.get(type);
    synchronized (pool) {
      ParkingSpot spot = pool.poll();
      if (spot == null) {
        return Optional.empty();
      }
      spot.markOccupied();
      return Optional.of(spot);
    }
  }

  public void releaseSpot(ParkingSpot spot) {
    spot.markFree();
    Deque<ParkingSpot> pool = freeSpotsByType.get(spot.getType());
    synchronized (pool) {
      pool.push(spot);
    }
  }

  public int freeSpotCount(VehicleType type) {
    Deque<ParkingSpot> pool = freeSpotsByType.get(type);
    synchronized (pool) {
      return pool.size();
    }
  }
}
