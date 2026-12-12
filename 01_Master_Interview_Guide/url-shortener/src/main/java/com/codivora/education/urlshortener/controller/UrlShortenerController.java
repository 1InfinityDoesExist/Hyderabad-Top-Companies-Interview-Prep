package com.codivora.education.urlshortener.controller;

import com.codivora.education.urlshortener.dto.ShortenRequest;
import com.codivora.education.urlshortener.dto.ShortenResponse;
import com.codivora.education.urlshortener.service.UrlShortenerService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UrlShortenerController {

  private final UrlShortenerService urlShortenerService;

  public UrlShortenerController(UrlShortenerService urlShortenerService) {
    this.urlShortenerService = urlShortenerService;
  }

  @PostMapping("/shorten")
  public ResponseEntity<ShortenResponse> shorten(@Valid @RequestBody ShortenRequest request) {
    ShortenResponse response = urlShortenerService.shorten(request.longUrl());
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping("/{code}")
  public ResponseEntity<Void> resolve(@PathVariable String code) {
    return urlShortenerService
        .resolve(code)
        .map(
            longUrl ->
                ResponseEntity.status(HttpStatus.FOUND).location(URI.create(longUrl)).<Void>build())
        .orElseGet(() -> ResponseEntity.notFound().build());
  }
}
