package com.codivora.education.parkinglot;

import java.math.BigDecimal;
import java.time.Duration;

public final class HourlyFeeStrategy implements FeeStrategy {

  private final BigDecimal ratePerHour;

  public HourlyFeeStrategy(BigDecimal ratePerHour) {
    this.ratePerHour = ratePerHour;
  }

  @Override
  public BigDecimal calculate(Duration parkedDuration) {
    long minutes = parkedDuration.toMinutes();
    long hours = Math.max(1, minutes / 60 + (minutes % 60 == 0 ? 0 : 1));
    return ratePerHour.multiply(BigDecimal.valueOf(hours));
  }
}
