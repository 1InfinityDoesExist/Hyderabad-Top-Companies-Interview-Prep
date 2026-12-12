package com.codivora.education.outboxpattern.controller;

import com.codivora.education.outboxpattern.dto.CreateOrderRequest;
import com.codivora.education.outboxpattern.dto.OrderResponse;
import com.codivora.education.outboxpattern.dto.OutboxSummaryResponse;
import com.codivora.education.outboxpattern.dto.PublishedEventResponse;
import com.codivora.education.outboxpattern.service.OrderService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class OrderController {

  private final OrderService orderService;

  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  @PostMapping("/orders")
  public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody CreateOrderRequest request) {
    OrderResponse response = orderService.placeOrder(request);
    return ResponseEntity.created(URI.create("/api/orders/" + response.id())).body(response);
  }

  @PostMapping("/orders/broken")
  public ResponseEntity<OrderResponse> placeOrderWithBrokenDualWrite(
      @Valid @RequestBody CreateOrderRequest request) {
    return ResponseEntity.ok(orderService.placeOrderWithBrokenDualWrite(request));
  }

  @GetMapping("/orders")
  public List<OrderResponse> listOrders() {
    return orderService.listOrders();
  }

  @GetMapping("/outbox")
  public OutboxSummaryResponse listOutbox() {
    return orderService.listOutbox();
  }

  @GetMapping("/published")
  public List<PublishedEventResponse> listPublished() {
    return orderService.listPublished();
  }
}
