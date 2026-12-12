package com.codivora.education.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record ShortenRequest(@NotBlank @Size(max = 2048) @URL String longUrl) {}
