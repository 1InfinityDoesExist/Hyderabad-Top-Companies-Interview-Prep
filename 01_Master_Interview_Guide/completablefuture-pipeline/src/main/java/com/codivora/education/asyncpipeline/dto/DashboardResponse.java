package com.codivora.education.asyncpipeline.dto;

import java.util.List;

public record DashboardResponse(
    long userId,
    String profileName,
    int orderCount,
    List<String> recommendations,
    boolean degraded) {}
