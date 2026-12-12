package com.codivora.education.outboxpattern.service;

import com.codivora.education.outboxpattern.domain.CustomerOrder;

final class OrderEventPayload {

  private OrderEventPayload() {}

  static String orderPlaced(CustomerOrder order) {
    return "{\"orderId\":%d,\"customerId\":\"%s\",\"sku\":\"%s\",\"quantity\":%d,\"amount\":%s}"
        .formatted(
            order.getId(),
            order.getCustomerId(),
            order.getSku(),
            order.getQuantity(),
            order.getAmount().toPlainString());
  }
}
