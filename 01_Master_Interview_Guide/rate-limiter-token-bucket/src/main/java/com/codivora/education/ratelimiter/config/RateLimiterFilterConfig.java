package com.codivora.education.ratelimiter.config;

import com.codivora.education.ratelimiter.filter.RateLimitingFilter;
import com.codivora.education.ratelimiter.service.RateLimiterService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RateLimiterFilterConfig {

  @Bean
  public FilterRegistrationBean<RateLimitingFilter> rateLimitingFilterRegistration(
      RateLimiterService rateLimiterService, ObjectMapper objectMapper) {
    FilterRegistrationBean<RateLimitingFilter> registration = new FilterRegistrationBean<>();
    registration.setFilter(new RateLimitingFilter(rateLimiterService, objectMapper));
    registration.addUrlPatterns("/api/ping");
    registration.setOrder(1);
    return registration;
  }
}
