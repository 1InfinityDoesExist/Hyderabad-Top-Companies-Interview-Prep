package com.codivora.education.collectionsinternals;

public final class GoodKey {

  private final String id;

  public GoodKey(String id) {
    this.id = id;
  }

  public String id() {
    return id;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof GoodKey key && key.id.equals(this.id);
  }

  @Override
  public int hashCode() {
    return id.hashCode();
  }

  @Override
  public String toString() {
    return "GoodKey[" + id + "]";
  }
}
