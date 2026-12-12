package com.codivora.education.parkinglot;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ParkingLotDemo {

  private ParkingLotDemo() {}

  private static Level buildLevel(String levelId, int motorcycles, int compacts, int larges) {
    List<ParkingSpot> spots =
        Stream.of(
                spotsOfType(levelId, "M", motorcycles, VehicleType.MOTORCYCLE),
                spotsOfType(levelId, "C", compacts, VehicleType.COMPACT),
                spotsOfType(levelId, "L", larges, VehicleType.LARGE))
            .flatMap(s -> s)
            .toList();
    return new Level(levelId, spots);
  }

  private static Stream<ParkingSpot> spotsOfType(
      String levelId, String prefix, int count, VehicleType type) {
    return IntStream.rangeClosed(1, count)
        .mapToObj(i -> new ParkingSpot(levelId + "-" + prefix + i, type));
  }

  static void demonstrateBasicParkingFlow() {
    System.out.println("=== Basic Parking Flow with Strategy-Based Fee Calculation ===");
    Level level = buildLevel("L1", 2, 2, 1);
    ParkingLot lot = new ParkingLot(List.of(level));

    Vehicle motorcycle = new Vehicle("KA-01-HH-1234", VehicleType.MOTORCYCLE);
    Optional<ParkingSpot> assignedSpot = lot.findAndAllocateSpot(motorcycle.type());
    ParkingSpot spot = assignedSpot.orElseThrow();
    Instant entryTime = Instant.now().minus(Duration.ofMinutes(90));
    Ticket ticket = new Ticket("T-1001", motorcycle, spot, entryTime);
    System.out.println("parked " + motorcycle.licensePlate() + " at spot " + spot.getSpotId());
    System.out.println(
        "free motorcycle spots after parking -> " + level.freeSpotCount(VehicleType.MOTORCYCLE));

    PaymentCalculator paymentCalculator =
        new PaymentCalculator(new HourlyRateFeeStrategy(BigDecimal.valueOf(20)));
    Instant exitTime = Instant.now();
    BigDecimal fee = paymentCalculator.calculateFee(ticket, exitTime);
    System.out.println("parked for ~90 minutes, billed hours rounded up, fee -> " + fee);

    lot.releaseSpot(level, spot);
    System.out.println(
        "released spot, free motorcycle spots now -> "
            + level.freeSpotCount(VehicleType.MOTORCYCLE));
  }

  static void demonstrateConcurrentRaceForLastSpot() throws InterruptedException {
    System.out.println();
    System.out.println("=== Two Threads Racing for the Last Compact Spot ===");
    Level level = buildLevel("L2", 0, 1, 0);
    ParkingLot lot = new ParkingLot(List.of(level));
    System.out.println("level has exactly 1 free compact spot before the race");

    CountDownLatch startSignal = new CountDownLatch(1);
    AtomicReference<Optional<ParkingSpot>> resultA = new AtomicReference<>();
    AtomicReference<Optional<ParkingSpot>> resultB = new AtomicReference<>();

    Thread threadA =
        new Thread(
            () -> {
              awaitSignal(startSignal);
              resultA.set(lot.findAndAllocateSpot(VehicleType.COMPACT));
            },
            "vehicle-A");
    Thread threadB =
        new Thread(
            () -> {
              awaitSignal(startSignal);
              resultB.set(lot.findAndAllocateSpot(VehicleType.COMPACT));
            },
            "vehicle-B");

    threadA.start();
    threadB.start();
    startSignal.countDown();
    threadA.join();
    threadB.join();

    boolean aSucceeded = resultA.get().isPresent();
    boolean bSucceeded = resultB.get().isPresent();
    System.out.println("vehicle-A result -> " + describeResult(resultA.get()));
    System.out.println("vehicle-B result -> " + describeResult(resultB.get()));
    System.out.println("exactly one thread got the spot -> " + (aSucceeded ^ bSucceeded));
    System.out.println(
        "free compact spots after the race -> " + level.freeSpotCount(VehicleType.COMPACT));
  }

  private static String describeResult(Optional<ParkingSpot> result) {
    return result.map(spot -> "got spot " + spot.getSpotId()).orElse("no spot available");
  }

  private static void awaitSignal(CountDownLatch latch) {
    try {
      latch.await();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  public static void main(String[] args) throws InterruptedException {
    demonstrateBasicParkingFlow();
    demonstrateConcurrentRaceForLastSpot();
  }
}
