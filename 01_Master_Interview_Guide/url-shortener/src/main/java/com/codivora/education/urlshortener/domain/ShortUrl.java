package com.codivora.education.urlshortener.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "short_urls")
public class ShortUrl {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(length = 2048, nullable = false)
  private String longUrl;

  protected ShortUrl() {}

  public ShortUrl(String longUrl) {
    this.longUrl = longUrl;
  }

  public Long getId() {
    return id;
  }

  public String getLongUrl() {
    return longUrl;
  }
}
