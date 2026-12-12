package com.codivora.education.parkinglot;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

public final class PaymentCalculator {

  private final FeeStrategy feeStrategy;

  public PaymentCalculator(FeeStrategy feeStrategy) {
    this.feeStrategy = feeStrategy;
  }

  public BigDecimal calculateFee(Ticket ticket, Instant exitTime) {
    Duration parkedDuration = Duration.between(ticket.entryTime(), exitTime);
    return feeStrategy.calculateFee(parkedDuration);
  }
}
