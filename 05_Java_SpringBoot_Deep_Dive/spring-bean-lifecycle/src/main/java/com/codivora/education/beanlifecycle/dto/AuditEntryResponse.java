package com.codivora.education.beanlifecycle.dto;

import com.codivora.education.beanlifecycle.entity.AuditEntry;
import java.time.Instant;

public record AuditEntryResponse(
    Long id, String callPath, boolean transactionActive, Instant recordedAt) {

  public static AuditEntryResponse from(AuditEntry entry) {
    return new AuditEntryResponse(
        entry.getId(), entry.getCallPath(), entry.isTransactionActive(), entry.getRecordedAt());
  }
}
