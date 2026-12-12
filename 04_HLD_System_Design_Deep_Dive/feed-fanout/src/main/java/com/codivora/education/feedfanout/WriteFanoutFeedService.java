package com.codivora.education.feedfanout;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.CopyOnWriteArrayList;

public class WriteFanoutFeedService implements FeedService {

  private final Map<String, List<String>> followersOf = new ConcurrentHashMap<>();
  private final Map<String, Deque<Post>> precomputedFeed = new ConcurrentHashMap<>();
  private final FeedMetrics metrics = new FeedMetrics();

  @Override
  public String name() {
    return "fan-out-on-write";
  }

  @Override
  public void follow(String followerId, String authorId) {
    followersOf.computeIfAbsent(authorId, key -> new CopyOnWriteArrayList<>()).add(followerId);
  }

  @Override
  public void publish(Post post) {
    metrics.recordPublish();
    followersOf
        .getOrDefault(post.authorId(), List.of())
        .forEach(
            follower -> {
              precomputedFeed
                  .computeIfAbsent(follower, key -> new ConcurrentLinkedDeque<>())
                  .addFirst(post);
              metrics.recordFeedWrite();
            });
  }

  @Override
  public List<Post> feedFor(String userId, List<String> followees, int limit) {
    metrics.recordFeedRead();
    return precomputedFeed.getOrDefault(userId, new ArrayDeque<>()).stream()
        .sorted(Comparator.comparing(Post::createdAt).reversed())
        .limit(limit)
        .toList();
  }

  @Override
  public FeedMetrics metrics() {
    return metrics;
  }
}
