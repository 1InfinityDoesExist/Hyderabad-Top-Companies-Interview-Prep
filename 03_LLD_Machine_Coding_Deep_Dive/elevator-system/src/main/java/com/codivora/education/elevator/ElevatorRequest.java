package com.codivora.education.elevator;

public final class ElevatorRequest {

  private final int floor;
  private final Direction direction;

  public ElevatorRequest(int floor, Direction direction) {
    this.floor = floor;
    this.direction = direction;
  }

  public int floor() {
    return floor;
  }

  public Direction direction() {
    return direction;
  }

  @Override
  public String toString() {
    return "floor " + floor + " going " + direction;
  }
}
