package com.codivora.education.nplusone.service;

import com.codivora.education.nplusone.domain.Order;
import com.codivora.education.nplusone.dto.OrderItemSummary;
import com.codivora.education.nplusone.dto.OrderSummary;
import com.codivora.education.nplusone.repository.OrderRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderQueryService {

  private final OrderRepository orderRepository;

  public OrderQueryService(OrderRepository orderRepository) {
    this.orderRepository = orderRepository;
  }

  @Transactional(readOnly = true)
  public List<OrderSummary> getOrdersNaive() {
    return orderRepository.findAll().stream().map(this::toSummary).toList();
  }

  @Transactional(readOnly = true)
  public List<OrderSummary> getOrdersOptimized() {
    return orderRepository.findAllWithItems().stream().map(this::toSummary).toList();
  }

  private OrderSummary toSummary(Order order) {
    List<OrderItemSummary> itemSummaries =
        order.getItems().stream()
            .map(item -> new OrderItemSummary(item.getProductName(), item.getQuantity()))
            .toList();
    return new OrderSummary(order.getId(), order.getCustomerName(), itemSummaries);
  }
}
