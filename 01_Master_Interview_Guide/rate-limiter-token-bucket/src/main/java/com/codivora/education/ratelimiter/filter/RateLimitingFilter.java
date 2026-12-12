package com.codivora.education.ratelimiter.filter;

import com.codivora.education.ratelimiter.dto.RateLimitErrorResponse;
import com.codivora.education.ratelimiter.service.RateLimiterService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

public final class RateLimitingFilter implements Filter {

  private static final String CLIENT_ID_HEADER = "X-Client-Id";
  private static final String DEFAULT_CLIENT_ID = "anonymous";
  private static final int RETRY_AFTER_SECONDS = 1;

  private final RateLimiterService rateLimiterService;
  private final ObjectMapper objectMapper;

  public RateLimitingFilter(RateLimiterService rateLimiterService, ObjectMapper objectMapper) {
    this.rateLimiterService = rateLimiterService;
    this.objectMapper = objectMapper;
  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest httpRequest = (HttpServletRequest) request;
    HttpServletResponse httpResponse = (HttpServletResponse) response;
    String clientId = resolveClientId(httpRequest);
    if (rateLimiterService.tryConsume(clientId)) {
      chain.doFilter(request, response);
      return;
    }
    rejectWithTooManyRequests(httpResponse);
  }

  private void rejectWithTooManyRequests(HttpServletResponse httpResponse) throws IOException {
    httpResponse.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
    httpResponse.setHeader("Retry-After", String.valueOf(RETRY_AFTER_SECONDS));
    httpResponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
    httpResponse
        .getWriter()
        .write(
            objectMapper.writeValueAsString(
                new RateLimitErrorResponse("rate limit exceeded", RETRY_AFTER_SECONDS)));
  }

  private String resolveClientId(HttpServletRequest request) {
    String header = request.getHeader(CLIENT_ID_HEADER);
    return header == null || header.isBlank() ? DEFAULT_CLIENT_ID : header;
  }
}
