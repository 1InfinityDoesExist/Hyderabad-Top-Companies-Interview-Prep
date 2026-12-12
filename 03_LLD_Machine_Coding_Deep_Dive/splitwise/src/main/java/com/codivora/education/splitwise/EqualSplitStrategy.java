package com.codivora.education.splitwise;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class EqualSplitStrategy implements SplitStrategy {

  @Override
  public Map<String, BigDecimal> computeShares(
      BigDecimal totalAmount, List<String> participants, Map<String, BigDecimal> shareInputs) {
    BigDecimal share =
        totalAmount.divide(BigDecimal.valueOf(participants.size()), 2, RoundingMode.HALF_UP);
    Map<String, BigDecimal> result = new LinkedHashMap<>();
    for (String p : participants) {
      result.put(p, share);
    }
    return result;
  }
}
