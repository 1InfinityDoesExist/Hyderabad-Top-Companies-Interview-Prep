package com.codivora.education.urlshortener.service;

import com.codivora.education.urlshortener.domain.ShortUrl;
import com.codivora.education.urlshortener.dto.CacheStatsResponse;
import com.codivora.education.urlshortener.dto.ShortenResponse;
import com.codivora.education.urlshortener.repository.ShortUrlRepository;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UrlShortenerService {

  private final ShortUrlRepository shortUrlRepository;
  private final String baseUrl;
  private final ConcurrentHashMap<String, String> codeToLongUrl = new ConcurrentHashMap<>();
  private final AtomicLong cacheHits = new AtomicLong();
  private final AtomicLong cacheMisses = new AtomicLong();
  private final AtomicLong databaseLookups = new AtomicLong();

  public UrlShortenerService(
      ShortUrlRepository shortUrlRepository, @Value("${app.base-url}") String baseUrl) {
    this.shortUrlRepository = shortUrlRepository;
    this.baseUrl = baseUrl;
  }

  @Transactional
  public ShortenResponse shorten(String longUrl) {
    ShortUrl saved = shortUrlRepository.save(new ShortUrl(longUrl));
    String code = Base62Codec.encode(saved.getId());
    return new ShortenResponse(code, baseUrl + "/api/" + code, longUrl, saved.getId());
  }

  @Transactional(readOnly = true)
  public Optional<String> resolve(String code) {
    String cached = codeToLongUrl.get(code);
    if (cached != null) {
      cacheHits.incrementAndGet();
      return Optional.of(cached);
    }
    cacheMisses.incrementAndGet();
    return decodeSafely(code)
        .flatMap(this::loadFromDatabase)
        .map(longUrl -> populateCache(code, longUrl));
  }

  public CacheStatsResponse stats() {
    long hits = cacheHits.get();
    long misses = cacheMisses.get();
    long total = hits + misses;
    String ratio = total == 0 ? "n/a" : String.format("%.1f%%", 100.0 * hits / total);
    return new CacheStatsResponse(hits, misses, databaseLookups.get(), codeToLongUrl.size(), ratio);
  }

  private Optional<String> loadFromDatabase(long id) {
    databaseLookups.incrementAndGet();
    return shortUrlRepository.findById(id).map(ShortUrl::getLongUrl);
  }

  private Optional<Long> decodeSafely(String code) {
    try {
      return Optional.of(Base62Codec.decode(code));
    } catch (IllegalArgumentException e) {
      return Optional.empty();
    }
  }

  private String populateCache(String code, String longUrl) {
    codeToLongUrl.put(code, longUrl);
    return longUrl;
  }
}
