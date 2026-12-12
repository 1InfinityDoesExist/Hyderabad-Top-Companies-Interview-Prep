package com.codivora.education.urlshortener.service;

final class Base62Codec {

  private static final String ALPHABET =
      "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
  private static final int BASE = ALPHABET.length();

  private Base62Codec() {}

  static String encode(long value) {
    if (value == 0) {
      return String.valueOf(ALPHABET.charAt(0));
    }
    StringBuilder encoded = new StringBuilder();
    long remaining = value;
    while (remaining > 0) {
      int digit = (int) (remaining % BASE);
      encoded.append(ALPHABET.charAt(digit));
      remaining /= BASE;
    }
    return encoded.reverse().toString();
  }

  static long decode(String code) {
    long decoded = 0;
    for (int i = 0; i < code.length(); i++) {
      int digit = ALPHABET.indexOf(code.charAt(i));
      if (digit < 0) {
        throw new IllegalArgumentException("invalid base62 character in code: " + code);
      }
      decoded = decoded * BASE + digit;
    }
    return decoded;
  }
}
