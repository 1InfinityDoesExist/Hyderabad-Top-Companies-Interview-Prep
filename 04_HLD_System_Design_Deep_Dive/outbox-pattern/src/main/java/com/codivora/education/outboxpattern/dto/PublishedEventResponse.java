package com.codivora.education.outboxpattern.dto;

import java.time.Instant;

public record PublishedEventResponse(
    Long outboxId, String eventType, String aggregateId, String payload, Instant publishedAt) {}
