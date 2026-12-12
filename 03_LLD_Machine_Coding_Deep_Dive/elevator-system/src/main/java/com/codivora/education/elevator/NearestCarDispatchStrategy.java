package com.codivora.education.elevator;

import java.util.Comparator;
import java.util.List;

public final class NearestCarDispatchStrategy implements DispatchStrategy {

  @Override
  public Elevator selectElevator(List<Elevator> elevators, ElevatorRequest request) {
    return elevators.stream()
        .min(Comparator.comparingInt(e -> Math.abs(e.currentFloor() - request.floor())))
        .orElseThrow(() -> new IllegalStateException("No elevators configured"));
  }
}
