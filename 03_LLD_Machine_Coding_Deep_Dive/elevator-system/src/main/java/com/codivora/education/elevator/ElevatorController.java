package com.codivora.education.elevator;

import java.util.List;

public final class ElevatorController {

  private final List<Elevator> elevators;
  private final DispatchStrategy dispatchStrategy;

  public ElevatorController(List<Elevator> elevators, DispatchStrategy dispatchStrategy) {
    this.elevators = elevators;
    this.dispatchStrategy = dispatchStrategy;
  }

  public Elevator requestElevator(ElevatorRequest request) {
    Elevator chosen = dispatchStrategy.selectElevator(elevators, request);
    chosen.addStop(request.floor());
    return chosen;
  }

  public List<Elevator> elevators() {
    return elevators;
  }

  public void step() {
    elevators.forEach(Elevator::step);
  }
}
