package com.codivora.education.beanlifecycle.service;

import com.codivora.education.beanlifecycle.entity.AuditEntry;
import com.codivora.education.beanlifecycle.repository.AuditEntryRepository;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class OrderService {

  private final AuditEntryRepository repository;
  private final ApplicationContext context;

  public OrderService(AuditEntryRepository repository, ApplicationContext context) {
    this.repository = repository;
    this.context = context;
  }

  public String brokenSelfInvocation() {
    return this.transactionalWork("brokenSelfInvocation");
  }

  public String worksThroughProxy() {
    return context.getBean(OrderService.class).transactionalWork("worksThroughProxy");
  }

  @Transactional
  public String transactionalWork(String callPath) {
    boolean active = TransactionSynchronizationManager.isActualTransactionActive();
    repository.save(new AuditEntry(callPath, active));
    return active ? "transaction ACTIVE" : "NO transaction";
  }

  public boolean isProxied() {
    return context.getBean(OrderService.class) != this;
  }

  public String proxyClassName() {
    return context.getBean(OrderService.class).getClass().getName();
  }

  public String targetClassName() {
    return getClass().getName();
  }
}
