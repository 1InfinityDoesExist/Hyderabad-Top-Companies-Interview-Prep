package com.codivora.education.urlshortener.repository;

import com.codivora.education.urlshortener.domain.ShortUrl;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long> {}
