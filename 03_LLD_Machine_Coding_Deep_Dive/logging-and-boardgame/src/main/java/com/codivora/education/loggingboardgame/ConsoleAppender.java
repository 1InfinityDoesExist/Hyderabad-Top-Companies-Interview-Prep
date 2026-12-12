package com.codivora.education.loggingboardgame;

public final class ConsoleAppender implements LogAppender {

  private final LogLevel minimumLevel;

  public ConsoleAppender(LogLevel minimumLevel) {
    this.minimumLevel = minimumLevel;
  }

  @Override
  public void append(LogLevel level, String message) {
    if (level.ordinal() >= minimumLevel.ordinal()) {
      System.out.println("[" + level + "] " + message);
    }
  }

  public LogLevel minimumLevel() {
    return minimumLevel;
  }
}
