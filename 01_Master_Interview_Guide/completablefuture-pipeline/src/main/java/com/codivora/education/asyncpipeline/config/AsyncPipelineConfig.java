package com.codivora.education.asyncpipeline.config;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AsyncPipelineConfig {

  @Bean
  public Executor dashboardExecutor() {
    return Executors.newFixedThreadPool(4);
  }
}
