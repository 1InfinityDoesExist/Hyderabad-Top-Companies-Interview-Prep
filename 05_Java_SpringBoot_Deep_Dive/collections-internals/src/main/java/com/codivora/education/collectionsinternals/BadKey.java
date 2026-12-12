package com.codivora.education.collectionsinternals;

public final class BadKey {

  private final String id;

  public BadKey(String id) {
    this.id = id;
  }

  public String id() {
    return id;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof BadKey key && key.id.equals(this.id);
  }

  @Override
  public String toString() {
    return "BadKey[" + id + "]";
  }
}
