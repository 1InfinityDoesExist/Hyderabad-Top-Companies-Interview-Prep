package com.codivora.education.outboxpattern.dto;

import java.util.Map;

public record ValidationErrorResponse(String code, Map<String, String> fieldErrors) {}
