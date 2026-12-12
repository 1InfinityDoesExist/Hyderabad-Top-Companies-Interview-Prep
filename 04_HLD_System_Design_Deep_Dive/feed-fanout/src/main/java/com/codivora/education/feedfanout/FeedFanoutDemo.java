package com.codivora.education.feedfanout;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public final class FeedFanoutDemo {

  private static final Instant EPOCH = Instant.parse("2026-01-01T09:00:00Z");
  private static final int POSTS_PER_AUTHOR = 3;
  private static final int FEED_LIMIT = 10;

  private FeedFanoutDemo() {}

  public static void main(String[] args) {
    List<FeedService> services =
        List.of(new WriteFanoutFeedService(), new ReadFanoutFeedService(), new HybridFeedService());
    HybridFeedService hybrid = (HybridFeedService) services.get(2);

    printGraph(hybrid);
    services.forEach(SocialGraph::wireInto);
    Map<String, Map<String, Long>> perAuthorWriteCost = publishEverything(services);
    printWriteAmplification(services);
    printPerAuthorWriteCost(perAuthorWriteCost, services);
    printReadCost(services, hybrid);
    printFeedsAgree(services);
    printSlidingWindowCounter();
  }

  private static void printGraph(HybridFeedService hybrid) {
    System.out.println("=== 1. The social graph ===");
    System.out.printf("  celebrity threshold: %,d followers%n", hybrid.celebrityThreshold());
    System.out.printf("  %-16s %12s %12s%n", "author", "followers", "celebrity?");
    SocialGraph.authors()
        .forEach(
            author ->
                System.out.printf(
                    "  %-16s %12s %12s%n",
                    author,
                    String.format("%,d", SocialGraph.followerCount(author)),
                    SocialGraph.followerCount(author) >= hybrid.celebrityThreshold()
                        ? "YES"
                        : "no"));
    SocialGraph.readers()
        .forEach(
            reader ->
                System.out.printf("  %s follows %s%n", reader, SocialGraph.followeesOf(reader)));
    System.out.println();
  }

  private static Map<String, Map<String, Long>> publishEverything(List<FeedService> services) {
    Map<String, Map<String, Long>> perAuthorWriteCost = new LinkedHashMap<>();
    List<Post> posts = buildPosts();
    posts.forEach(
        post ->
            services.forEach(
                service -> {
                  long before = service.metrics().feedWrites();
                  service.publish(post);
                  long cost = service.metrics().feedWrites() - before;
                  perAuthorWriteCost
                      .computeIfAbsent(post.authorId(), key -> new LinkedHashMap<>())
                      .putIfAbsent(service.name(), cost);
                }));
    return perAuthorWriteCost;
  }

  private static List<Post> buildPosts() {
    List<String> authors = SocialGraph.authors();
    return IntStream.range(0, authors.size() * POSTS_PER_AUTHOR)
        .mapToObj(
            index -> {
              String author = authors.get(index % authors.size());
              return new Post(
                  "post-" + index,
                  author,
                  author + " post #" + (index / authors.size() + 1),
                  EPOCH.plusSeconds(index * 60L));
            })
        .toList();
  }

  private static void printWriteAmplification(List<FeedService> services) {
    System.out.println("=== 2. Write amplification: feed writes per published post ===");
    System.out.printf("  %-18s %8s %14s %16s%n", "strategy", "posts", "feed writes", "writes/post");
    services.forEach(
        service ->
            System.out.printf(
                "  %-18s %8d %14s %16.1f%n",
                service.name(),
                service.metrics().postsPublished(),
                String.format("%,d", service.metrics().feedWrites()),
                service.metrics().writeAmplification()));
    System.out.println();
  }

  private static void printPerAuthorWriteCost(
      Map<String, Map<String, Long>> perAuthorWriteCost, List<FeedService> services) {
    System.out.println("=== 3. Cost of ONE post, per author ===");
    System.out.printf(
        "  %-16s %10s %16s %16s %10s%n",
        "author",
        "followers",
        services.get(0).name(),
        services.get(1).name(),
        services.get(2).name());
    SocialGraph.authors()
        .forEach(
            author -> {
              Map<String, Long> cost = perAuthorWriteCost.getOrDefault(author, Map.of());
              System.out.printf(
                  "  %-16s %10s %16s %16s %10s%n",
                  author,
                  String.format("%,d", SocialGraph.followerCount(author)),
                  String.format("%,d", cost.getOrDefault(services.get(0).name(), 0L)),
                  String.format("%,d", cost.getOrDefault(services.get(1).name(), 0L)),
                  String.format("%,d", cost.getOrDefault(services.get(2).name(), 0L)));
            });
    System.out.println("  the celebrity post costs 12,000 writes under pure write-fanout and 1");
    System.out.println("  under hybrid - that single row is the whole reason hybrid exists.");
    System.out.println("  a normal author pays ONE extra write in hybrid (the author timeline).");
    System.out.println();
  }

  private static void printReadCost(List<FeedService> services, HybridFeedService hybrid) {
    System.out.println("=== 4. Cost of ONE feed request, per reader ===");
    System.out.printf(
        "  %-10s %-10s %16s %16s %10s%n",
        "reader",
        "followees",
        services.get(0).name(),
        services.get(1).name(),
        services.get(2).name());
    SocialGraph.readers()
        .forEach(
            reader -> {
              List<String> followees = SocialGraph.followeesOf(reader);
              List<Long> costs =
                  services.stream()
                      .map(
                          service -> {
                            long before = service.metrics().feedReads();
                            service.feedFor(reader, followees, FEED_LIMIT);
                            return service.metrics().feedReads() - before;
                          })
                      .toList();
              long celebrities = followees.stream().filter(hybrid::isCelebrity).count();
              System.out.printf(
                  "  %-10s %-10s %16d %16d %10d%n",
                  reader,
                  followees.size() + " (" + celebrities + " celeb)",
                  costs.get(0),
                  costs.get(1),
                  costs.get(2));
            });
    System.out.println("  hybrid keeps a reader who follows no celebrity at ONE lookup, exactly");
    System.out.println("  like write-fanout; each celebrity followed adds one extra lookup.");
    System.out.println();
  }

  private static void printFeedsAgree(List<FeedService> services) {
    System.out.println("=== 5. All three strategies return the same feed ===");
    SocialGraph.readers()
        .forEach(
            reader -> {
              List<String> followees = SocialGraph.followeesOf(reader);
              List<List<String>> feeds =
                  services.stream()
                      .map(
                          service ->
                              service.feedFor(reader, followees, FEED_LIMIT).stream()
                                  .map(Post::id)
                                  .toList())
                      .toList();
              boolean identical = feeds.stream().distinct().count() == 1;
              System.out.printf(
                  "  %-10s identical=%s  top-%d=%s%n", reader, identical, FEED_LIMIT, feeds.get(0));
            });
    System.out.println("  same answer, three very different cost profiles.");
    System.out.println();
  }

  private static int eventsInMinute(int minute) {
    return 4 + minute % 5;
  }

  private static void printSlidingWindowCounter() {
    System.out.println("=== 6. SlidingWindowCounter: same events, two window sizes ===");
    SlidingWindowCounter tenMinutes = new SlidingWindowCounter(Duration.ofMinutes(10));
    SlidingWindowCounter oneHour = new SlidingWindowCounter(Duration.ofHours(1));
    long base = EPOCH.toEpochMilli();
    List<String> samples = new ArrayList<>();
    IntStream.range(0, 120)
        .forEach(
            minute -> {
              long at = base + minute * 60_000L + 1_000L;
              IntStream.range(0, eventsInMinute(minute))
                  .forEach(
                      event -> {
                        tenMinutes.increment(at);
                        oneHour.increment(at);
                      });
              if (minute % 20 == 19) {
                samples.add(
                    String.format(
                        "t+%dmin 10min=%d 60min=%d",
                        minute + 1, tenMinutes.count(at), oneHour.count(at)));
              }
            });

    long now = base + 119 * 60_000L + 30_000L;
    long totalEvents = IntStream.range(0, 120).map(FeedFanoutDemo::eventsInMinute).sum();
    System.out.printf("  events recorded over 120 simulated minutes : %d%n", totalEvents);
    System.out.printf(
        "  count in the last 10 minutes               : %d (%d buckets kept)%n",
        tenMinutes.count(now), tenMinutes.retainedBuckets());
    System.out.printf(
        "  count in the last 60 minutes               : %d (%d buckets kept)%n",
        oneHour.count(now), oneHour.retainedBuckets());
    System.out.println("  one bucket per minute, older buckets evicted on every touch - memory");
    System.out.println("  is O(window in minutes), not O(events).");
    System.out.println();

    System.out.println("  sampled while the clock advanced:");
    samples.forEach(sample -> System.out.println("    " + sample));
    System.out.println("  the 10-minute counter stays flat once the window is full; the 1-hour");
    System.out.println("  counter keeps climbing until its own window fills at t+60min.");
  }
}
