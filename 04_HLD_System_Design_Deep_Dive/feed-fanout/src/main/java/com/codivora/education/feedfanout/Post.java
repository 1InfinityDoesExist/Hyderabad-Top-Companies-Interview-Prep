package com.codivora.education.feedfanout;

import java.time.Instant;

public record Post(String id, String authorId, String text, Instant createdAt) {

  public Post {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("post id must not be blank");
    }
    if (authorId == null || authorId.isBlank()) {
      throw new IllegalArgumentException("authorId must not be blank");
    }
  }
}
