package com.codivora.education.outboxpattern.dto;

import java.util.List;

public record OutboxSummaryResponse(long pending, long sent, List<OutboxEventResponse> events) {}
