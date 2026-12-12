package com.codivora.education.nplusone.controller;

import com.codivora.education.nplusone.dto.OrderSummary;
import com.codivora.education.nplusone.service.OrderQueryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

  private final OrderQueryService orderQueryService;

  public OrderController(OrderQueryService orderQueryService) {
    this.orderQueryService = orderQueryService;
  }

  @GetMapping("/naive")
  public List<OrderSummary> getOrdersNaive() {
    return orderQueryService.getOrdersNaive();
  }

  @GetMapping("/optimized")
  public List<OrderSummary> getOrdersOptimized() {
    return orderQueryService.getOrdersOptimized();
  }
}
