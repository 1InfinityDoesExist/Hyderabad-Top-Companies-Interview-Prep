package com.codivora.education.urlshortener.dto;

import java.util.Map;

public record ValidationErrorResponse(String code, Map<String, String> fieldErrors) {}
