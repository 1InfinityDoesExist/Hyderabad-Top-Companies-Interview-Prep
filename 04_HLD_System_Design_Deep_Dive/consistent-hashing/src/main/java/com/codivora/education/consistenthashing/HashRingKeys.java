package com.codivora.education.consistenthashing;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.stream.IntStream;

public final class HashRingKeys {

  private HashRingKeys() {}

  public static long hash(String value) {
    byte[] digest = digestOf(value);
    long folded =
        IntStream.range(0, 8)
            .mapToLong(index -> ((long) (digest[index] & 0xff)) << (8 * index))
            .reduce(0L, (left, right) -> left | right);
    return folded & Long.MAX_VALUE;
  }

  private static byte[] digestOf(String value) {
    try {
      return MessageDigest.getInstance("MD5").digest(value.getBytes(StandardCharsets.UTF_8));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("MD5 is required but unavailable", e);
    }
  }
}
