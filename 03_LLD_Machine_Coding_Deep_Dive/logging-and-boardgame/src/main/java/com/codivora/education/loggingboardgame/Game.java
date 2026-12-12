package com.codivora.education.loggingboardgame;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class Game {

  private final Board board;
  private final Dice dice;
  private final Map<String, Integer> positions = new LinkedHashMap<>();

  public Game(Board board, Dice dice, List<String> players) {
    this.board = board;
    this.dice = dice;
    for (String player : players) {
      positions.put(player, 0);
    }
  }

  public Optional<String> playTurn(String player) {
    int roll = dice.roll();
    int candidate = positions.get(player) + roll;
    int resolved = board.resolvePosition(candidate);
    if (resolved == -1) {
      return Optional.empty();
    }
    positions.put(player, resolved);
    return resolved == board.size() ? Optional.of(player) : Optional.empty();
  }

  public int position(String player) {
    return positions.get(player);
  }

  public List<String> players() {
    return List.copyOf(positions.keySet());
  }
}
