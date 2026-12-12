package com.codivora.education.consistenthashing;

import java.util.List;

public final class ModuloSharding {

  private ModuloSharding() {}

  public static String getNode(String key, List<String> nodes) {
    if (nodes.isEmpty()) {
      throw new IllegalStateException("no nodes available");
    }
    int index = (int) Math.floorMod(HashRingKeys.hash(key), nodes.size());
    return nodes.get(index);
  }
}
