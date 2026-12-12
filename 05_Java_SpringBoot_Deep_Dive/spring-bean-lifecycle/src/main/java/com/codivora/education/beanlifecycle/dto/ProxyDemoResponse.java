package com.codivora.education.beanlifecycle.dto;

public record ProxyDemoResponse(
    String brokenSelfInvocation,
    String worksThroughProxy,
    boolean serviceIsProxied,
    String proxyClass,
    String targetClass,
    String explanation) {}
