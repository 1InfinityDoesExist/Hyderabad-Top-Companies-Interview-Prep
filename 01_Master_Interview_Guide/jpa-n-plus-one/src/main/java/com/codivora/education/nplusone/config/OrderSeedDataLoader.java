package com.codivora.education.nplusone.config;

import com.codivora.education.nplusone.domain.Order;
import com.codivora.education.nplusone.domain.OrderItem;
import com.codivora.education.nplusone.repository.OrderRepository;
import java.util.stream.IntStream;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class OrderSeedDataLoader implements CommandLineRunner {

  private static final int ORDER_COUNT = 5;
  private static final int ITEMS_PER_ORDER = 3;

  private final OrderRepository orderRepository;

  public OrderSeedDataLoader(OrderRepository orderRepository) {
    this.orderRepository = orderRepository;
  }

  @Override
  public void run(String... args) {
    if (orderRepository.count() > 0) {
      return;
    }
    IntStream.rangeClosed(1, ORDER_COUNT)
        .forEach(
            orderNumber -> {
              Order order = new Order("customer-" + orderNumber);
              IntStream.rangeClosed(1, ITEMS_PER_ORDER)
                  .forEach(
                      itemNumber ->
                          order.addItem(
                              new OrderItem(
                                  "product-" + orderNumber + "-" + itemNumber, itemNumber)));
              orderRepository.save(order);
            });
  }
}
