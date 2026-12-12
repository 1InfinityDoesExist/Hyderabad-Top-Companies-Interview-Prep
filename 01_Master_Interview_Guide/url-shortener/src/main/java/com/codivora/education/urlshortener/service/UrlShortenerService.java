package com.codivora.education.urlshortener.service;

import com.codivora.education.urlshortener.domain.ShortUrl;
import com.codivora.education.urlshortener.dto.ShortenResponse;
import com.codivora.education.urlshortener.repository.ShortUrlRepository;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UrlShortenerService {

  private final ShortUrlRepository shortUrlRepository;
  private final String baseUrl;
  private final ConcurrentHashMap<String, String> codeToLongUrlCache = new ConcurrentHashMap<>();

  public UrlShortenerService(
      ShortUrlRepository shortUrlRepository, @Value("${app.base-url}") String baseUrl) {
    this.shortUrlRepository = shortUrlRepository;
    this.baseUrl = baseUrl;
  }

  @Transactional
  public ShortenResponse shorten(String longUrl) {
    ShortUrl saved = shortUrlRepository.save(new ShortUrl(longUrl));
    String code = Base62Codec.encode(saved.getId());
    codeToLongUrlCache.put(code, longUrl);
    return new ShortenResponse(code, baseUrl + "/api/" + code, longUrl);
  }

  @Transactional(readOnly = true)
  public Optional<String> resolve(String code) {
    String cached = codeToLongUrlCache.get(code);
    if (cached != null) {
      return Optional.of(cached);
    }
    return decodeSafely(code)
        .flatMap(shortUrlRepository::findById)
        .map(ShortUrl::getLongUrl)
        .map(longUrl -> cacheAndReturn(code, longUrl));
  }

  private Optional<Long> decodeSafely(String code) {
    try {
      return Optional.of(Base62Codec.decode(code));
    } catch (IllegalArgumentException e) {
      return Optional.empty();
    }
  }

  private String cacheAndReturn(String code, String longUrl) {
    codeToLongUrlCache.put(code, longUrl);
    return longUrl;
  }
}
