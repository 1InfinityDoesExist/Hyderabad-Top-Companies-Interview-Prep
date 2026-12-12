package com.codivora.education.parkinglot;

import java.math.BigDecimal;
import java.time.Duration;

public interface FeeStrategy {

  BigDecimal calculate(Duration parkedDuration);
}
