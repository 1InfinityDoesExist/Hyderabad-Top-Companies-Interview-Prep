package com.codivora.education.parkinglot;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.stream.IntStream;

public final class ParkingLotDemo {

  private ParkingLotDemo() {}

  public static void main(String[] args) throws InterruptedException {
    Level level = buildLevel(1, 2, 1);
    ParkingLot lot = new ParkingLot(List.of(level), new HourlyFeeStrategy(new BigDecimal("40.00")));

    System.out.println("=== Parking vehicles ===");
    Ticket bike = park(lot, new Vehicle("TS09-BK-1111", VehicleType.MOTORCYCLE));
    Ticket compactOne = park(lot, new Vehicle("TS09-CA-2222", VehicleType.COMPACT));
    Ticket compactTwo = park(lot, new Vehicle("TS09-CA-3333", VehicleType.COMPACT));
    Ticket truck = park(lot, new Vehicle("TS09-TR-4444", VehicleType.LARGE));
    System.out.println("free compact spots left: " + level.freeCount(VehicleType.COMPACT));

    System.out.println();
    System.out.println("=== Lot full for COMPACT ===");
    Optional<Ticket> overflow = lot.parkVehicle(new Vehicle("TS09-CA-5555", VehicleType.COMPACT));
    System.out.println("parkVehicle(COMPACT) -> " + overflow);
    System.out.println("isPresent = " + overflow.isPresent());

    System.out.println();
    System.out.println("=== Exit and fee ===");
    BigDecimal fee = lot.exitVehicle(compactOne.spot().id(), level);
    System.out.println(
        "ticket " + compactOne.id() + " left spot " + compactOne.spot().id() + ", fee = " + fee);
    System.out.println("free compact spots left: " + level.freeCount(VehicleType.COMPACT));
    System.out.println("bike ticket " + bike.id() + " on spot " + bike.spot().id());
    System.out.println("compact ticket " + compactTwo.id() + " on spot " + compactTwo.spot().id());
    System.out.println("large ticket " + truck.id() + " on spot " + truck.spot().id());

    System.out.println();
    System.out.println("=== Two threads racing for the last COMPACT spot ===");
    raceForLastCompactSpot();
  }

  private static Ticket park(ParkingLot lot, Vehicle vehicle) {
    Ticket ticket =
        lot.parkVehicle(vehicle).orElseThrow(() -> new IllegalStateException("expected a spot"));
    System.out.println(
        "parked "
            + vehicle.licensePlate()
            + " ("
            + vehicle.type()
            + ") -> ticket "
            + ticket.id()
            + " spot "
            + ticket.spot().id());
    return ticket;
  }

  private static void raceForLastCompactSpot() throws InterruptedException {
    Level level = buildLevel(0, 1, 0);
    ParkingLot lot = new ParkingLot(List.of(level), new HourlyFeeStrategy(new BigDecimal("40.00")));
    CountDownLatch start = new CountDownLatch(1);
    CountDownLatch done = new CountDownLatch(2);
    List<String> winners = new CopyOnWriteArrayList<>();
    List<String> losers = new CopyOnWriteArrayList<>();

    IntStream.rangeClosed(1, 2)
        .forEach(
            i -> {
              Vehicle vehicle = new Vehicle("RACER-" + i, VehicleType.COMPACT);
              Thread thread =
                  new Thread(
                      () -> {
                        try {
                          start.await();
                          Optional<Ticket> ticket = lot.parkVehicle(vehicle);
                          if (ticket.isPresent()) {
                            String spotId = ticket.get().spot().id();
                            winners.add(vehicle.licensePlate() + " got " + spotId);
                          } else {
                            losers.add(vehicle.licensePlate() + " got nothing");
                          }
                        } catch (InterruptedException e) {
                          Thread.currentThread().interrupt();
                        } finally {
                          done.countDown();
                        }
                      },
                      "racer-" + i);
              thread.start();
            });

    start.countDown();
    done.await();
    System.out.println("winners: " + winners);
    System.out.println("losers : " + losers);
    System.out.println("exactly one winner = " + (winners.size() == 1));
  }

  private static Level buildLevel(int motorcycles, int compacts, int large) {
    return new Level(
        Map.of(
            VehicleType.MOTORCYCLE, spots("M", VehicleType.MOTORCYCLE, motorcycles),
            VehicleType.COMPACT, spots("C", VehicleType.COMPACT, compacts),
            VehicleType.LARGE, spots("L", VehicleType.LARGE, large)));
  }

  private static List<ParkingSpot> spots(String prefix, VehicleType type, int count) {
    return IntStream.rangeClosed(1, count)
        .mapToObj(i -> new ParkingSpot(prefix + i, type))
        .toList();
  }
}
