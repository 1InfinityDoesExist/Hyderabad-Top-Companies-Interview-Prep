package com.codivora.education.urlshortener.dto;

public record CacheStatsResponse(
    long cacheHits, long cacheMisses, long databaseLookups, int cachedEntries, String hitRatio) {}
