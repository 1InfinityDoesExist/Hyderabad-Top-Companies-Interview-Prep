package com.codivora.education.parkinglot;

import java.time.Instant;

public final class Ticket {

  private final String id;
  private final ParkingSpot spot;
  private final Vehicle vehicle;
  private final Instant entryTime;

  public Ticket(String id, ParkingSpot spot, Vehicle vehicle, Instant entryTime) {
    this.id = id;
    this.spot = spot;
    this.vehicle = vehicle;
    this.entryTime = entryTime;
  }

  public String id() {
    return id;
  }

  public ParkingSpot spot() {
    return spot;
  }

  public Vehicle vehicle() {
    return vehicle;
  }

  public Instant entryTime() {
    return entryTime;
  }
}
