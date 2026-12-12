package com.codivora.education.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

public record ShortenRequest(@NotBlank @URL String longUrl) {}
