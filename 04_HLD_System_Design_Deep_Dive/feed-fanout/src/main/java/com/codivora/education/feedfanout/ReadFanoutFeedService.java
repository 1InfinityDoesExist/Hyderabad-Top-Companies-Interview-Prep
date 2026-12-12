package com.codivora.education.feedfanout;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class ReadFanoutFeedService implements FeedService {

  private final Map<String, List<Post>> postsByAuthor = new ConcurrentHashMap<>();
  private final FeedMetrics metrics = new FeedMetrics();

  @Override
  public String name() {
    return "fan-out-on-read";
  }

  @Override
  public void follow(String followerId, String authorId) {
    postsByAuthor.computeIfAbsent(authorId, key -> new CopyOnWriteArrayList<>());
  }

  @Override
  public void publish(Post post) {
    metrics.recordPublish();
    postsByAuthor.computeIfAbsent(post.authorId(), key -> new CopyOnWriteArrayList<>()).add(post);
    metrics.recordFeedWrite();
  }

  @Override
  public List<Post> feedFor(String userId, List<String> followees, int limit) {
    followees.forEach(author -> metrics.recordFeedRead());
    return followees.stream()
        .flatMap(author -> postsByAuthor.getOrDefault(author, List.of()).stream())
        .sorted(Comparator.comparing(Post::createdAt).reversed())
        .limit(limit)
        .toList();
  }

  @Override
  public FeedMetrics metrics() {
    return metrics;
  }
}
