package com.codivora.education.beanlifecycle.controller;

import com.codivora.education.beanlifecycle.dto.AuditEntryResponse;
import com.codivora.education.beanlifecycle.dto.LifecycleResponse;
import com.codivora.education.beanlifecycle.dto.ProxyDemoResponse;
import com.codivora.education.beanlifecycle.lifecycle.LifecycleAwareBean;
import com.codivora.education.beanlifecycle.lifecycle.LifecycleTracer;
import com.codivora.education.beanlifecycle.repository.AuditEntryRepository;
import com.codivora.education.beanlifecycle.service.OrderService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class LifecycleController {

  private static final String EXPLANATION =
      "brokenSelfInvocation calls this.transactionalWork(), which never leaves the object, "
          + "so the proxy that opens the transaction is bypassed. worksThroughProxy fetches the "
          + "proxy from the ApplicationContext first, so the call goes through the interceptor "
          + "chain and a real transaction is started.";

  private final OrderService orderService;
  private final LifecycleAwareBean lifecycleAwareBean;
  private final AuditEntryRepository auditEntryRepository;

  public LifecycleController(
      OrderService orderService,
      LifecycleAwareBean lifecycleAwareBean,
      AuditEntryRepository auditEntryRepository) {
    this.orderService = orderService;
    this.lifecycleAwareBean = lifecycleAwareBean;
    this.auditEntryRepository = auditEntryRepository;
  }

  @GetMapping("/proxy-demo")
  public ProxyDemoResponse proxyDemo() {
    return new ProxyDemoResponse(
        orderService.brokenSelfInvocation(),
        orderService.worksThroughProxy(),
        orderService.isProxied(),
        orderService.proxyClassName(),
        orderService.targetClassName(),
        EXPLANATION);
  }

  @GetMapping("/lifecycle")
  public LifecycleResponse lifecycle() {
    return new LifecycleResponse(
        lifecycleAwareBean.beanName(),
        lifecycleAwareBean.beanDefinitionCount(),
        LifecycleTracer.steps());
  }

  @GetMapping("/audit")
  public List<AuditEntryResponse> audit() {
    return auditEntryRepository.findAll().stream().map(AuditEntryResponse::from).toList();
  }
}
