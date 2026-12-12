package com.codivora.education.elevator;

import java.util.Collections;
import java.util.concurrent.PriorityBlockingQueue;

public final class Elevator {

  private final int id;
  private volatile int currentFloor;
  private volatile Direction direction = Direction.IDLE;
  private final PriorityBlockingQueue<Integer> upStops = new PriorityBlockingQueue<>();
  private final PriorityBlockingQueue<Integer> downStops =
      new PriorityBlockingQueue<>(11, Collections.reverseOrder());

  public Elevator(int id, int startFloor) {
    this.id = id;
    this.currentFloor = startFloor;
  }

  public synchronized void addStop(int floor) {
    if (floor > currentFloor) {
      upStops.add(floor);
      if (direction == Direction.IDLE) {
        direction = Direction.UP;
      }
    } else if (floor < currentFloor) {
      downStops.add(floor);
      if (direction == Direction.IDLE) {
        direction = Direction.DOWN;
      }
    }
  }

  public synchronized void step() {
    var stops = direction == Direction.UP ? upStops : downStops;
    if (stops.isEmpty()) {
      if (direction == Direction.UP && !downStops.isEmpty()) {
        direction = Direction.DOWN;
      } else if (direction == Direction.DOWN && !upStops.isEmpty()) {
        direction = Direction.UP;
      } else {
        direction = Direction.IDLE;
      }
      return;
    }
    currentFloor = stops.poll();
  }

  public int currentFloor() {
    return currentFloor;
  }

  public Direction direction() {
    return direction;
  }

  public int id() {
    return id;
  }

  public synchronized int pendingStops() {
    return upStops.size() + downStops.size();
  }
}
