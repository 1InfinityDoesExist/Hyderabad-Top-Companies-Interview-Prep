package com.codivora.education.feedfanout;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;

public class HybridFeedService implements FeedService {

  private static final int CELEBRITY_FOLLOWER_THRESHOLD = 10_000;

  private final Map<String, List<String>> followersOf = new ConcurrentHashMap<>();
  private final Map<String, Deque<Post>> precomputedFeed = new ConcurrentHashMap<>();
  private final Map<String, List<Post>> postsByAuthor = new ConcurrentHashMap<>();
  private final FeedMetrics metrics = new FeedMetrics();

  @Override
  public String name() {
    return "hybrid";
  }

  public int celebrityThreshold() {
    return CELEBRITY_FOLLOWER_THRESHOLD;
  }

  @Override
  public void follow(String followerId, String authorId) {
    followersOf.computeIfAbsent(authorId, key -> new CopyOnWriteArrayList<>()).add(followerId);
  }

  @Override
  public void publish(Post post) {
    metrics.recordPublish();
    postsByAuthor.computeIfAbsent(post.authorId(), k -> new CopyOnWriteArrayList<>()).add(post);
    metrics.recordFeedWrite();
    List<String> followers = followersOf.getOrDefault(post.authorId(), List.of());
    if (followers.size() >= CELEBRITY_FOLLOWER_THRESHOLD) {
      return;
    }
    followers.forEach(
        follower -> {
          precomputedFeed
              .computeIfAbsent(follower, k -> new ConcurrentLinkedDeque<>())
              .addFirst(post);
          metrics.recordFeedWrite();
        });
  }

  @Override
  public List<Post> feedFor(String userId, List<String> followees, int limit) {
    metrics.recordFeedRead();
    Stream<Post> precomputed = precomputedFeed.getOrDefault(userId, new ArrayDeque<>()).stream();
    List<String> celebrityFollowees = followees.stream().filter(this::isCelebrity).toList();
    celebrityFollowees.forEach(author -> metrics.recordFeedRead());
    Stream<Post> celebrityPosts =
        celebrityFollowees.stream()
            .flatMap(author -> postsByAuthor.getOrDefault(author, List.of()).stream());
    return Stream.concat(precomputed, celebrityPosts)
        .sorted(Comparator.comparing(Post::createdAt).reversed())
        .limit(limit)
        .toList();
  }

  public boolean isCelebrity(String authorId) {
    return followersOf.getOrDefault(authorId, List.of()).size() >= CELEBRITY_FOLLOWER_THRESHOLD;
  }

  @Override
  public FeedMetrics metrics() {
    return metrics;
  }
}
