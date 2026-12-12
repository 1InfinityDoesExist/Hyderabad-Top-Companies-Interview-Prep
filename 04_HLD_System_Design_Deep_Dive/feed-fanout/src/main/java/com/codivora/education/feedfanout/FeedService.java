package com.codivora.education.feedfanout;

import java.util.List;

public interface FeedService {

  String name();

  void follow(String followerId, String authorId);

  void publish(Post post);

  List<Post> feedFor(String userId, List<String> followees, int limit);

  FeedMetrics metrics();
}
