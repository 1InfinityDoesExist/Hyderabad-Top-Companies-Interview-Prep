package com.codivora.education.nplusone.config;

import com.codivora.education.nplusone.entity.Order;
import com.codivora.education.nplusone.entity.OrderItem;
import com.codivora.education.nplusone.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.IntStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SeedData implements CommandLineRunner {

  private static final Logger log = LoggerFactory.getLogger(SeedData.class);
  private static final List<String> CUSTOMERS =
      List.of(
          "Ananya Rao", "Vikram Shetty", "Priya Nair", "Rahul Iyer", "Meera Joshi", "Arjun Menon");

  private final OrderRepository orderRepository;
  private final int orderCount;
  private final int itemsPerOrder;

  public SeedData(
      OrderRepository orderRepository,
      @Value("${app.seed.orders}") int orderCount,
      @Value("${app.seed.items-per-order}") int itemsPerOrder) {
    this.orderRepository = orderRepository;
    this.orderCount = orderCount;
    this.itemsPerOrder = itemsPerOrder;
  }

  @Override
  @Transactional
  public void run(String... args) {
    List<Order> orders =
        IntStream.range(0, orderCount).mapToObj(index -> buildOrder(index)).toList();
    orderRepository.saveAll(orders);
    log.info("seeded {} orders with {} items each", orderCount, itemsPerOrder);
  }

  private Order buildOrder(int index) {
    Order order = new Order(CUSTOMERS.get(index % CUSTOMERS.size()));
    IntStream.rangeClosed(1, itemsPerOrder)
        .forEach(
            item ->
                order.addItem(
                    new OrderItem(
                        "SKU-" + (index + 1) + "-" + item, item, BigDecimal.valueOf(499L * item))));
    return order;
  }
}
