package com.codivora.education.parkinglot;

public final class ParkingSpot {

  private final String id;
  private final VehicleType type;

  public ParkingSpot(String id, VehicleType type) {
    this.id = id;
    this.type = type;
  }

  public String id() {
    return id;
  }

  public VehicleType type() {
    return type;
  }
}
