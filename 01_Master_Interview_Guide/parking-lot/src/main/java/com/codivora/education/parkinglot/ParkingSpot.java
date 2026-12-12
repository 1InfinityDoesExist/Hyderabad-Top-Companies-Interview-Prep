package com.codivora.education.parkinglot;

public final class ParkingSpot {

  private final String spotId;
  private final VehicleType type;
  private boolean occupied;

  public ParkingSpot(String spotId, VehicleType type) {
    this.spotId = spotId;
    this.type = type;
    this.occupied = false;
  }

  public String getSpotId() {
    return spotId;
  }

  public VehicleType getType() {
    return type;
  }

  public boolean isOccupied() {
    return occupied;
  }

  public void markOccupied() {
    this.occupied = true;
  }

  public void markFree() {
    this.occupied = false;
  }
}
