package com.codivora.education.outboxpattern.messaging;

import com.codivora.education.outboxpattern.domain.OutboxEvent;
import com.codivora.education.outboxpattern.dto.PublishedEventResponse;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class MessageBrokerGateway {

  private static final Logger log = LoggerFactory.getLogger(MessageBrokerGateway.class);

  private final PublishedEventLog publishedEventLog;

  public MessageBrokerGateway(PublishedEventLog publishedEventLog) {
    this.publishedEventLog = publishedEventLog;
  }

  public void publish(OutboxEvent event) {
    log.info(
        "PUBLISH topic=orders eventType={} aggregateId={} payload={}",
        event.getEventType(),
        event.getAggregateId(),
        event.getPayload());
    publishedEventLog.record(
        new PublishedEventResponse(
            event.getId(),
            event.getEventType(),
            event.getAggregateId(),
            event.getPayload(),
            Instant.now()));
  }
}
