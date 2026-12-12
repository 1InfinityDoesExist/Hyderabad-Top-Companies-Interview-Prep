package com.codivora.education.asyncpipeline.dto;

import java.util.List;

public record RecommendationsResponse(long userId, List<String> items, boolean available) {}
