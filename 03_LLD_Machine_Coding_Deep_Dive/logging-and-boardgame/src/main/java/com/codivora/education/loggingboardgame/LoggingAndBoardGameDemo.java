package com.codivora.education.loggingboardgame;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public final class LoggingAndBoardGameDemo {

  private LoggingAndBoardGameDemo() {}

  public static void main(String[] args) {
    runLoggingFramework();
    System.out.println();
    runSnakeAndLadder();
  }

  private static void runLoggingFramework() {
    System.out.println("=== A single appender with minimumLevel = WARN ===");
    Logger quiet = new Logger(List.of(new ConsoleAppender(LogLevel.WARN)));
    emit(quiet, LogLevel.INFO, "cache warmed with 240 entries");
    emit(quiet, LogLevel.WARN, "connection pool at 90% utilisation");
    emit(quiet, LogLevel.ERROR, "payment gateway timed out after 30s");

    System.out.println();
    System.out.println("=== Two appenders: INFO-min and ERROR-min, one log call fans out ===");
    Logger fanOut =
        new Logger(
            List.of(new ConsoleAppender(LogLevel.INFO), new ConsoleAppender(LogLevel.ERROR)));
    emit(fanOut, LogLevel.INFO, "order 8814 accepted");
    emit(fanOut, LogLevel.ERROR, "order 8814 could not be persisted");
  }

  private static void emit(Logger logger, LogLevel level, String message) {
    System.out.println("logger.log(" + level + ", \"" + message + "\") produces:");
    logger.log(level, message);
    System.out.println("  (end of appender output)");
  }

  private static void runSnakeAndLadder() {
    System.out.println("=== Snake and ladder with a deterministic dice ===");
    Board board = new Board(30, new TreeMap<>(Map.of(5, 14, 9, 27, 17, 6, 23, 11, 28, 12)));
    ScriptedDice dice = new ScriptedDice(List.of(5, 3, 3, 6, 3, 5, 1, 3));
    Game game = new Game(board, dice, List.of("Asha", "Bilal"));
    Logger log = new Logger(List.of(new ConsoleAppender(LogLevel.INFO)));

    System.out.println("board size " + board.size() + ", jumps " + board.jumps());
    System.out.println("dice script 5, 3, 3, 6, 3, 5, 1, 3");
    System.out.println();

    List<String> players = game.players();
    Optional<String> winner = Optional.empty();
    int turn = 0;
    while (winner.isEmpty() && turn < 20) {
      String player = players.get(turn % players.size());
      int before = game.position(player);
      winner = game.playTurn(player);
      report(log, board, dice, game, player, before);
      turn++;
    }
    System.out.println();
    System.out.println("winner: " + winner.orElse("nobody"));
    players.forEach(p -> System.out.println("  " + p + " finished on square " + game.position(p)));
  }

  private static void report(
      Logger log, Board board, ScriptedDice dice, Game game, String player, int before) {
    int roll = dice.lastRoll();
    int candidate = before + roll;
    int after = game.position(player);
    if (candidate > board.size()) {
      log.log(
          LogLevel.WARN,
          player
              + " rolled "
              + roll
              + ": "
              + before
              + " + "
              + roll
              + " = "
              + candidate
              + " overshoots "
              + board.size()
              + ", turn forfeited (stays on "
              + after
              + ")");
      return;
    }
    String jump = "";
    if (after > candidate) {
      jump = " ladder " + candidate + " -> " + after;
    } else if (after < candidate) {
      jump = " snake " + candidate + " -> " + after;
    }
    String suffix = after == board.size() ? " WINS" : jump;
    log.log(LogLevel.INFO, player + " rolled " + roll + ": " + before + " -> " + after + suffix);
  }
}
