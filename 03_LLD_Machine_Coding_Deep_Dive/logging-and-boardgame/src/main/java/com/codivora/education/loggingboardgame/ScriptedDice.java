package com.codivora.education.loggingboardgame;

import java.util.List;

public final class ScriptedDice implements Dice {

  private final List<Integer> script;
  private int cursor;
  private int lastRoll;

  public ScriptedDice(List<Integer> script) {
    if (script.isEmpty()) {
      throw new IllegalArgumentException("Dice script must not be empty");
    }
    this.script = List.copyOf(script);
  }

  @Override
  public int roll() {
    lastRoll = script.get(cursor % script.size());
    cursor++;
    return lastRoll;
  }

  public int lastRoll() {
    return lastRoll;
  }
}
