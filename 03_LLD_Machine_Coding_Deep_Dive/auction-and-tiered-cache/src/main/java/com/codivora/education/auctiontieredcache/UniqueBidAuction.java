package com.codivora.education.auctiontieredcache;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public final class UniqueBidAuction {

  private final Map<Integer, Integer> bidCountByAmount = new TreeMap<>(Collections.reverseOrder());
  private final Map<Integer, String> firstBidderByAmount = new HashMap<>();

  public synchronized void placeBid(String bidderId, int amount) {
    bidCountByAmount.merge(amount, 1, Integer::sum);
    firstBidderByAmount.putIfAbsent(amount, bidderId);
  }

  public synchronized Optional<String> winningBidder() {
    for (var entry : bidCountByAmount.entrySet()) {
      if (entry.getValue() == 1) {
        return Optional.of(firstBidderByAmount.get(entry.getKey()));
      }
    }
    return Optional.empty();
  }

  public synchronized Map<Integer, Integer> bidCounts() {
    return new TreeMap<>(bidCountByAmount);
  }
}
