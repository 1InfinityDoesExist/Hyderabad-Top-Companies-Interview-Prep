package com.codivora.education.loggingboardgame;

import java.util.List;

public final class Logger {

  private final List<LogAppender> appenders;

  public Logger(List<LogAppender> appenders) {
    this.appenders = appenders;
  }

  public void log(LogLevel level, String message) {
    for (LogAppender appender : appenders) {
      appender.append(level, message);
    }
  }
}
