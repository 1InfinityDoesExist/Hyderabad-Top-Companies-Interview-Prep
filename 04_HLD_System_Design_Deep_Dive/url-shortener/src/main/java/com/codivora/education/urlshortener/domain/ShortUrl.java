package com.codivora.education.urlshortener.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "short_urls")
public class ShortUrl {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "short_url_id_seq")
  @SequenceGenerator(
      name = "short_url_id_seq",
      sequenceName = "short_url_id_seq",
      initialValue = 100_000_000,
      allocationSize = 1)
  private Long id;

  @Column(name = "long_url", length = 2048, nullable = false)
  private String longUrl;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected ShortUrl() {}

  public ShortUrl(String longUrl) {
    this.longUrl = longUrl;
    this.createdAt = Instant.now();
  }

  public Long getId() {
    return id;
  }

  public String getLongUrl() {
    return longUrl;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
