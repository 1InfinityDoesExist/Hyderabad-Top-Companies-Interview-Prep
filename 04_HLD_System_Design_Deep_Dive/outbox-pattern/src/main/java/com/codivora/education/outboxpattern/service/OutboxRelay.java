package com.codivora.education.outboxpattern.service;

import com.codivora.education.outboxpattern.domain.OutboxEvent;
import com.codivora.education.outboxpattern.domain.OutboxStatus;
import com.codivora.education.outboxpattern.messaging.MessageBrokerGateway;
import com.codivora.education.outboxpattern.repository.OutboxEventRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Limit;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxRelay {

  private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);

  private final OutboxEventRepository outboxEventRepository;
  private final MessageBrokerGateway messageBrokerGateway;
  private final int batchSize;

  public OutboxRelay(
      OutboxEventRepository outboxEventRepository,
      MessageBrokerGateway messageBrokerGateway,
      @Value("${app.outbox.batch-size}") int batchSize) {
    this.outboxEventRepository = outboxEventRepository;
    this.messageBrokerGateway = messageBrokerGateway;
    this.batchSize = batchSize;
  }

  @Scheduled(fixedDelayString = "${app.outbox.relay-delay-millis}")
  @Transactional
  public void relayPendingEvents() {
    List<OutboxEvent> pending =
        outboxEventRepository.findByStatusOrderByIdAsc(OutboxStatus.PENDING, Limit.of(batchSize));
    if (pending.isEmpty()) {
      return;
    }
    pending.forEach(this::publishAndMarkSent);
    log.info("outbox relay published {} event(s)", pending.size());
  }

  private void publishAndMarkSent(OutboxEvent event) {
    messageBrokerGateway.publish(event);
    event.markSent();
  }
}
