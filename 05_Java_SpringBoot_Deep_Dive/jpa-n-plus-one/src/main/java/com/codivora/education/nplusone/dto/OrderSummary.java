package com.codivora.education.nplusone.dto;

import com.codivora.education.nplusone.entity.Order;
import java.math.BigDecimal;
import java.util.List;

public record OrderSummary(Long id, String customerName, int itemCount, BigDecimal total) {

  public static OrderSummary from(Order order) {
    List<BigDecimal> lineTotals =
        order.getItems().stream()
            .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
            .toList();
    return new OrderSummary(
        order.getId(),
        order.getCustomerName(),
        order.getItems().size(),
        lineTotals.stream().reduce(BigDecimal.ZERO, BigDecimal::add));
  }
}
