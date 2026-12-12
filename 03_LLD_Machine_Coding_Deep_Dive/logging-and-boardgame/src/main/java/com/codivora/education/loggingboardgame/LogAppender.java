package com.codivora.education.loggingboardgame;

public interface LogAppender {

  void append(LogLevel level, String message);
}
