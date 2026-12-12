package com.codivora.education.beanlifecycle.lifecycle;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component
public class LifecycleAwareBean implements BeanNameAware, ApplicationContextAware {

  private String beanName;
  private ApplicationContext applicationContext;

  public LifecycleAwareBean() {
    LifecycleTracer.record("constructor - dependencies injected, nothing Spring-aware yet");
  }

  @Override
  public void setBeanName(String name) {
    this.beanName = name;
    LifecycleTracer.record("BeanNameAware.setBeanName -> " + name);
  }

  @Override
  public void setApplicationContext(ApplicationContext context) throws BeansException {
    this.applicationContext = context;
    LifecycleTracer.record(
        "ApplicationContextAware.setApplicationContext -> context id " + context.getId());
  }

  @PostConstruct
  public void warmUp() {
    LifecycleTracer.record("@PostConstruct - safe to use injected collaborators");
  }

  @PreDestroy
  public void drain() {
    LifecycleTracer.record("@PreDestroy - context closing, release resources here");
  }

  public String beanName() {
    return beanName;
  }

  public int beanDefinitionCount() {
    return applicationContext.getBeanDefinitionCount();
  }
}
