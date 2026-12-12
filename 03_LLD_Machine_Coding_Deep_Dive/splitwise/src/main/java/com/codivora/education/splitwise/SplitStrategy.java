package com.codivora.education.splitwise;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface SplitStrategy {

  Map<String, BigDecimal> computeShares(
      BigDecimal totalAmount, List<String> participants, Map<String, BigDecimal> shareInputs);
}
