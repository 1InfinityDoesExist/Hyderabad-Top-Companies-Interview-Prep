package com.codivora.education.parkinglot;

public final class Vehicle {

  private final String licensePlate;
  private final VehicleType type;

  public Vehicle(String licensePlate, VehicleType type) {
    this.licensePlate = licensePlate;
    this.type = type;
  }

  public VehicleType type() {
    return type;
  }

  public String licensePlate() {
    return licensePlate;
  }
}
