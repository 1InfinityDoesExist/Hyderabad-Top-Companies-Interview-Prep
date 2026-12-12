package com.codivora.education.loggingboardgame;

import java.util.Map;

public final class Board {

  private final int size;
  private final Map<Integer, Integer> jumps;

  public Board(int size, Map<Integer, Integer> jumps) {
    this.size = size;
    this.jumps = jumps;
  }

  public int resolvePosition(int rawPosition) {
    if (rawPosition > size) {
      return -1;
    }
    return jumps.getOrDefault(rawPosition, rawPosition);
  }

  public int size() {
    return size;
  }

  public Map<Integer, Integer> jumps() {
    return jumps;
  }
}
