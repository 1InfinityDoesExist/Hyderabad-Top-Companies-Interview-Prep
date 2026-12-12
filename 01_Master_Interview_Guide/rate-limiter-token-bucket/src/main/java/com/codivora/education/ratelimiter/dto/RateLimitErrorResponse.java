package com.codivora.education.ratelimiter.dto;

public record RateLimitErrorResponse(String error, int retryAfterSeconds) {}
