package com.codivora.education.outboxpattern.service;

import com.codivora.education.outboxpattern.domain.CustomerOrder;
import com.codivora.education.outboxpattern.domain.OutboxEvent;
import com.codivora.education.outboxpattern.domain.OutboxStatus;
import com.codivora.education.outboxpattern.dto.CreateOrderRequest;
import com.codivora.education.outboxpattern.dto.OrderResponse;
import com.codivora.education.outboxpattern.dto.OutboxEventResponse;
import com.codivora.education.outboxpattern.dto.OutboxSummaryResponse;
import com.codivora.education.outboxpattern.dto.PublishedEventResponse;
import com.codivora.education.outboxpattern.exception.MessageBrokerUnavailableException;
import com.codivora.education.outboxpattern.messaging.PublishedEventLog;
import com.codivora.education.outboxpattern.repository.CustomerOrderRepository;
import com.codivora.education.outboxpattern.repository.OutboxEventRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

  private final CustomerOrderRepository customerOrderRepository;
  private final OutboxEventRepository outboxEventRepository;
  private final PublishedEventLog publishedEventLog;
  private final OrderWriter orderWriter;

  public OrderService(
      CustomerOrderRepository customerOrderRepository,
      OutboxEventRepository outboxEventRepository,
      PublishedEventLog publishedEventLog,
      OrderWriter orderWriter) {
    this.customerOrderRepository = customerOrderRepository;
    this.outboxEventRepository = outboxEventRepository;
    this.publishedEventLog = publishedEventLog;
    this.orderWriter = orderWriter;
  }

  @Transactional
  public OrderResponse placeOrder(CreateOrderRequest request) {
    CustomerOrder order =
        customerOrderRepository.save(
            new CustomerOrder(
                request.customerId(), request.sku(), request.quantity(), request.amount()));
    outboxEventRepository.save(
        new OutboxEvent(
            "Order",
            String.valueOf(order.getId()),
            "OrderPlaced",
            OrderEventPayload.orderPlaced(order)));
    return OrderResponse.from(order);
  }

  public OrderResponse placeOrderWithBrokenDualWrite(CreateOrderRequest request) {
    CustomerOrder order = orderWriter.persistOrderOnly(request);
    throw new MessageBrokerUnavailableException(
        "broker refused OrderPlaced for order "
            + order.getId()
            + "; the order row is already committed and no event will ever exist");
  }

  @Transactional(readOnly = true)
  public List<OrderResponse> listOrders() {
    return customerOrderRepository.findAll().stream().map(OrderResponse::from).toList();
  }

  @Transactional(readOnly = true)
  public OutboxSummaryResponse listOutbox() {
    List<OutboxEventResponse> events =
        outboxEventRepository.findAll().stream().map(OutboxEventResponse::from).toList();
    return new OutboxSummaryResponse(
        outboxEventRepository.countByStatus(OutboxStatus.PENDING),
        outboxEventRepository.countByStatus(OutboxStatus.SENT),
        events);
  }

  public List<PublishedEventResponse> listPublished() {
    return publishedEventLog.all();
  }
}
