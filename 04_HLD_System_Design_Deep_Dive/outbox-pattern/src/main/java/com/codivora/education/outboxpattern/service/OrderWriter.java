package com.codivora.education.outboxpattern.service;

import com.codivora.education.outboxpattern.domain.CustomerOrder;
import com.codivora.education.outboxpattern.dto.CreateOrderRequest;
import com.codivora.education.outboxpattern.repository.CustomerOrderRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderWriter {

  private final CustomerOrderRepository customerOrderRepository;

  public OrderWriter(CustomerOrderRepository customerOrderRepository) {
    this.customerOrderRepository = customerOrderRepository;
  }

  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public CustomerOrder persistOrderOnly(CreateOrderRequest request) {
    return customerOrderRepository.save(
        new CustomerOrder(
            request.customerId(), request.sku(), request.quantity(), request.amount()));
  }
}
