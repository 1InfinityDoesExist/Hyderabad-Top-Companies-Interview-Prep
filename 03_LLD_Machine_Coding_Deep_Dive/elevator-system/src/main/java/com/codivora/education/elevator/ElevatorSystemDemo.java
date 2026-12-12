package com.codivora.education.elevator;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class ElevatorSystemDemo {

  private ElevatorSystemDemo() {}

  public static void main(String[] args) {
    Elevator carA = new Elevator(1, 0);
    Elevator carB = new Elevator(2, 8);
    ElevatorController controller =
        new ElevatorController(List.of(carA, carB), new NearestCarDispatchStrategy());

    System.out.println("=== Initial state ===");
    printState(controller, "start");

    System.out.println();
    System.out.println("=== Dispatching hall calls (nearest car wins) ===");
    dispatch(controller, new ElevatorRequest(5, Direction.UP));
    dispatch(controller, new ElevatorRequest(2, Direction.DOWN));
    dispatch(controller, new ElevatorRequest(9, Direction.DOWN));
    dispatch(controller, new ElevatorRequest(1, Direction.UP));

    System.out.println();
    System.out.println("=== Stepping the simulation ===");
    IntStream.rangeClosed(1, 4)
        .forEach(
            tick -> {
              controller.step();
              printState(controller, "tick " + tick);
            });

    System.out.println();
    System.out.println("=== A late call once the cars have settled ===");
    dispatch(controller, new ElevatorRequest(0, Direction.DOWN));
    IntStream.rangeClosed(5, 6)
        .forEach(
            tick -> {
              controller.step();
              printState(controller, "tick " + tick);
            });
  }

  private static void dispatch(ElevatorController controller, ElevatorRequest request) {
    Elevator chosen = controller.requestElevator(request);
    System.out.println(
        "call at "
            + request
            + " -> car "
            + chosen.id()
            + " (was at floor "
            + chosen.currentFloor()
            + ", now heading "
            + chosen.direction()
            + ")");
  }

  private static void printState(ElevatorController controller, String label) {
    String snapshot =
        controller.elevators().stream()
            .map(
                e ->
                    "car "
                        + e.id()
                        + " floor "
                        + e.currentFloor()
                        + " "
                        + e.direction()
                        + " ("
                        + e.pendingStops()
                        + " stops queued)")
            .collect(Collectors.joining(" | "));
    System.out.println(pad(label) + snapshot);
  }

  private static String pad(String label) {
    return (label + "        ").substring(0, 8) + " : ";
  }
}
