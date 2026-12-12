package com.codivora.education.auctiontieredcache;

import java.util.Optional;

public interface CacheTier {

  Optional<String> get(String key);

  void put(String key, String value);
}
