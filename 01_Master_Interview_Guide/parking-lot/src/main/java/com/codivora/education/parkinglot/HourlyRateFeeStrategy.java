package com.codivora.education.parkinglot;

import java.math.BigDecimal;
import java.time.Duration;

public final class HourlyRateFeeStrategy implements FeeStrategy {

  private final BigDecimal ratePerHour;

  public HourlyRateFeeStrategy(BigDecimal ratePerHour) {
    this.ratePerHour = ratePerHour;
  }

  @Override
  public BigDecimal calculateFee(Duration parkedDuration) {
    long minutes = Math.max(parkedDuration.toMinutes(), 1);
    long billableHours = Math.max((minutes + 59) / 60, 1);
    return ratePerHour.multiply(BigDecimal.valueOf(billableHours));
  }
}
