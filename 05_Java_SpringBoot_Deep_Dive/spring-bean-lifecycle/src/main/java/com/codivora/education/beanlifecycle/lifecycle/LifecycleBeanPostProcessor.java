package com.codivora.education.beanlifecycle.lifecycle;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.PriorityOrdered;
import org.springframework.stereotype.Component;

@Component
public class LifecycleBeanPostProcessor implements BeanPostProcessor, PriorityOrdered {

  private static final String WATCHED_BEAN = "lifecycleAwareBean";

  @Override
  public Object postProcessBeforeInitialization(Object bean, String beanName)
      throws BeansException {
    if (WATCHED_BEAN.equals(beanName)) {
      LifecycleTracer.record("BeanPostProcessor.postProcessBeforeInitialization");
    }
    return bean;
  }

  @Override
  public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
    if (WATCHED_BEAN.equals(beanName)) {
      LifecycleTracer.record(
          "BeanPostProcessor.postProcessAfterInitialization - proxies are created here");
    }
    return bean;
  }

  @Override
  public int getOrder() {
    return PriorityOrdered.HIGHEST_PRECEDENCE;
  }
}
