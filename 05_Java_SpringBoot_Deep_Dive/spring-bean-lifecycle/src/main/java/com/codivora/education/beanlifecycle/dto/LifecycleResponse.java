package com.codivora.education.beanlifecycle.dto;

import java.util.List;

public record LifecycleResponse(String beanName, int beanDefinitions, List<String> steps) {}
