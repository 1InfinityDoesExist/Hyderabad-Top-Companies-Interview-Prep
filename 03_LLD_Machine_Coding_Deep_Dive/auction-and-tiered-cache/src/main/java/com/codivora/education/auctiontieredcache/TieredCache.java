package com.codivora.education.auctiontieredcache;

import java.util.List;
import java.util.Optional;

public final class TieredCache {

  private final List<CacheTier> tiers;

  public TieredCache(List<CacheTier> tiers) {
    this.tiers = tiers;
  }

  public Optional<String> get(String key) {
    for (int i = 0; i < tiers.size(); i++) {
      Optional<String> value = tiers.get(i).get(key);
      if (value.isPresent()) {
        for (int j = 0; j < i; j++) {
          tiers.get(j).put(key, value.get());
        }
        return value;
      }
    }
    return Optional.empty();
  }

  public void put(String key, String value) {
    tiers.forEach(tier -> tier.put(key, value));
  }
}
