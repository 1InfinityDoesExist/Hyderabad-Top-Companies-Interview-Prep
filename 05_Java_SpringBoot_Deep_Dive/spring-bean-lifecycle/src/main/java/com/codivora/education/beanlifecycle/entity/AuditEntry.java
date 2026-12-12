package com.codivora.education.beanlifecycle.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "audit_entry")
public class AuditEntry {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String callPath;

  @Column(nullable = false)
  private boolean transactionActive;

  @Column(nullable = false)
  private Instant recordedAt;

  protected AuditEntry() {}

  public AuditEntry(String callPath, boolean transactionActive) {
    this.callPath = callPath;
    this.transactionActive = transactionActive;
    this.recordedAt = Instant.now();
  }

  public Long getId() {
    return id;
  }

  public String getCallPath() {
    return callPath;
  }

  public boolean isTransactionActive() {
    return transactionActive;
  }

  public Instant getRecordedAt() {
    return recordedAt;
  }
}
