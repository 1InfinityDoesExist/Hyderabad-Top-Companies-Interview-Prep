package com.codivora.education.urlshortener.dto;

public record ShortenResponse(String code, String shortUrl, String longUrl, long id) {}
