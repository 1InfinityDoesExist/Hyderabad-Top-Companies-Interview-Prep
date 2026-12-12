package com.codivora.education.outboxpattern.dto;

import com.codivora.education.outboxpattern.domain.CustomerOrder;
import com.codivora.education.outboxpattern.domain.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponse(
    Long id,
    String customerId,
    String sku,
    int quantity,
    BigDecimal amount,
    OrderStatus status,
    Instant createdAt) {

  public static OrderResponse from(CustomerOrder order) {
    return new OrderResponse(
        order.getId(),
        order.getCustomerId(),
        order.getSku(),
        order.getQuantity(),
        order.getAmount(),
        order.getStatus(),
        order.getCreatedAt());
  }
}
