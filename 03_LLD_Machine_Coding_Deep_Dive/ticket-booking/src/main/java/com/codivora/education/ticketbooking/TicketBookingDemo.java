package com.codivora.education.ticketbooking;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.stream.IntStream;

public final class TicketBookingDemo {

  private TicketBookingDemo() {}

  public static void main(String[] args) throws InterruptedException {
    SeatBookingService service = new SeatBookingService();
    Duration normalHold = Duration.ofMinutes(5);

    System.out.println("=== Happy path ===");
    System.out.println("tryHold(A1, asha)      -> " + service.tryHold("A1", "asha", normalHold));
    System.out.println("holder(A1)             -> " + service.holder("A1"));
    System.out.println("confirmBooking(A1, asha) -> " + service.confirmBooking("A1", "asha"));
    System.out.println("isConfirmed(A1)        -> " + service.isConfirmed("A1"));
    System.out.println("holder(A1) after confirm -> " + service.holder("A1"));

    System.out.println();
    System.out.println("=== Someone else's seat ===");
    System.out.println("tryHold(B2, bilal)     -> " + service.tryHold("B2", "bilal", normalHold));
    System.out.println("tryHold(B2, chitra)    -> " + service.tryHold("B2", "chitra", normalHold));
    System.out.println("confirmBooking(B2, chitra) -> " + service.confirmBooking("B2", "chitra"));
    System.out.println("confirmBooking(B2, bilal)  -> " + service.confirmBooking("B2", "bilal"));

    System.out.println();
    System.out.println("=== Two users racing for seat C3 ===");
    raceForOneSeat();

    System.out.println();
    System.out.println("=== Hold expiry ===");
    SeatBookingService expiring = new SeatBookingService();
    Duration shortHold = Duration.ofMillis(150);
    System.out.println("tryHold(D4, dev, 150ms) -> " + expiring.tryHold("D4", "dev", shortHold));
    System.out.println("holder(D4)              -> " + expiring.holder("D4"));
    Thread.sleep(220L);
    System.out.println("... 220ms later, the hold has lapsed ...");
    System.out.println("confirmBooking(D4, dev) -> " + expiring.confirmBooking("D4", "dev"));
    System.out.println("isConfirmed(D4)         -> " + expiring.isConfirmed("D4"));
    System.out.println(
        "tryHold(D4, esha) reclaims the lapsed seat -> "
            + expiring.tryHold("D4", "esha", Duration.ofMinutes(5)));
    System.out.println("holder(D4)              -> " + expiring.holder("D4"));
    System.out.println("confirmBooking(D4, esha) -> " + expiring.confirmBooking("D4", "esha"));
  }

  private static void raceForOneSeat() throws InterruptedException {
    SeatBookingService service = new SeatBookingService();
    CountDownLatch start = new CountDownLatch(1);
    CountDownLatch done = new CountDownLatch(2);
    List<String> winners = new CopyOnWriteArrayList<>();
    List<String> losers = new CopyOnWriteArrayList<>();

    IntStream.rangeClosed(1, 2)
        .forEach(
            i -> {
              String user = "racer-" + i;
              new Thread(
                      () -> {
                        try {
                          start.await();
                          if (service.tryHold("C3", user, Duration.ofMinutes(5))) {
                            winners.add(user);
                          } else {
                            losers.add(user);
                          }
                        } catch (InterruptedException e) {
                          Thread.currentThread().interrupt();
                        } finally {
                          done.countDown();
                        }
                      },
                      user)
                  .start();
            });

    start.countDown();
    done.await();
    System.out.println("held by  : " + winners);
    System.out.println("rejected : " + losers);
    System.out.println("exactly one hold = " + (winners.size() == 1));
    System.out.println("holder(C3) = " + service.holder("C3"));
    losers.forEach(
        user ->
            System.out.println(
                "confirmBooking(C3, " + user + ") -> " + service.confirmBooking("C3", user)));
    winners.forEach(
        user ->
            System.out.println(
                "confirmBooking(C3, " + user + ") -> " + service.confirmBooking("C3", user)));
  }
}
