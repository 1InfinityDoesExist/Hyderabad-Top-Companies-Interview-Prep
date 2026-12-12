package com.codivora.education.auctiontieredcache;

import java.util.List;

public final class AuctionAndTieredCacheDemo {

  private AuctionAndTieredCacheDemo() {}

  public static void main(String[] args) {
    runAuction();
    System.out.println();
    runTieredCache();
  }

  private static void runAuction() {
    System.out.println("=== Unique-bid auction: the highest UNIQUE bid wins ===");
    UniqueBidAuction auction = new UniqueBidAuction();
    bid(auction, "asha", 500);
    bid(auction, "bilal", 800);
    bid(auction, "chitra", 800);
    bid(auction, "dev", 700);
    bid(auction, "esha", 500);
    bid(auction, "farhan", 650);

    System.out.println("bid counts (amount -> how many bidders): " + auction.bidCounts());
    System.out.println("highest bid overall : 800 (tied by bilal and chitra, so disqualified)");
    System.out.println("winner              : " + auction.winningBidder());

    System.out.println();
    System.out.println("=== Every bid tied: nobody wins ===");
    UniqueBidAuction tied = new UniqueBidAuction();
    bid(tied, "asha", 100);
    bid(tied, "bilal", 100);
    System.out.println("bid counts: " + tied.bidCounts());
    System.out.println("winner    : " + tied.winningBidder());
  }

  private static void bid(UniqueBidAuction auction, String bidder, int amount) {
    auction.placeBid(bidder, amount);
    System.out.println("  " + bidder + " bids " + amount);
  }

  private static void runTieredCache() {
    System.out.println("=== Tiered cache: L1 -> L2 -> L3 ===");
    InMemoryCacheTier l1 = new InMemoryCacheTier("L1");
    InMemoryCacheTier l2 = new InMemoryCacheTier("L2");
    InMemoryCacheTier l3 = new InMemoryCacheTier("L3");
    TieredCache cache = new TieredCache(List.of(l1, l2, l3));
    List<InMemoryCacheTier> tiers = List.of(l1, l2, l3);

    l3.put("product:42", "Wireless Keyboard");
    System.out.println("seeded L3 only:");
    tiers.forEach(tier -> System.out.println("  " + tier.stats()));

    System.out.println();
    System.out.println("get(product:42) -> " + cache.get("product:42"));
    System.out.println("after the L3 hit, the value has been pulled forward:");
    tiers.forEach(tier -> System.out.println("  " + tier.stats()));

    System.out.println();
    System.out.println("get(product:42) again -> " + cache.get("product:42"));
    System.out.println("this time L1 answers and the deeper tiers are never touched:");
    tiers.forEach(tier -> System.out.println("  " + tier.stats()));

    System.out.println();
    System.out.println("get(product:99) -> " + cache.get("product:99"));
    System.out.println("a full miss walks every tier and writes nothing:");
    tiers.forEach(tier -> System.out.println("  " + tier.stats()));

    System.out.println();
    cache.put("product:7", "Mechanical Mouse");
    System.out.println("put(product:7) writes through to every tier:");
    tiers.forEach(tier -> System.out.println("  " + tier.stats()));
  }
}
