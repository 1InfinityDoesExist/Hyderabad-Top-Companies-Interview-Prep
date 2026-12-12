package com.codivora.education.outboxpattern.dto;

import com.codivora.education.outboxpattern.domain.OutboxEvent;
import com.codivora.education.outboxpattern.domain.OutboxStatus;
import java.time.Instant;

public record OutboxEventResponse(
    Long id,
    String aggregateType,
    String aggregateId,
    String eventType,
    String payload,
    OutboxStatus status,
    Instant createdAt,
    Instant publishedAt,
    int attemptCount) {

  public static OutboxEventResponse from(OutboxEvent event) {
    return new OutboxEventResponse(
        event.getId(),
        event.getAggregateType(),
        event.getAggregateId(),
        event.getEventType(),
        event.getPayload(),
        event.getStatus(),
        event.getCreatedAt(),
        event.getPublishedAt(),
        event.getAttemptCount());
  }
}
