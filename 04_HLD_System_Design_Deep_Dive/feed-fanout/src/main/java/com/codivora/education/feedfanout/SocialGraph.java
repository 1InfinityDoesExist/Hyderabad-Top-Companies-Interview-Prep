package com.codivora.education.feedfanout;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class SocialGraph {

  public static final String CELEBRITY = "cricket-star";

  private static final Map<String, Integer> FOLLOWER_COUNTS = new LinkedHashMap<>();

  private static final Map<String, List<String>> FOLLOWEES =
      Map.of(
          "reader-1", List.of("cricket-star", "chef-anu", "devrel-kiran", "poet-meera"),
          "reader-2", List.of("chef-anu", "poet-meera", "photog-sam"));

  static {
    FOLLOWER_COUNTS.put("cricket-star", 12_000);
    FOLLOWER_COUNTS.put("chef-anu", 400);
    FOLLOWER_COUNTS.put("devrel-kiran", 300);
    FOLLOWER_COUNTS.put("poet-meera", 250);
    FOLLOWER_COUNTS.put("photog-sam", 150);
    FOLLOWER_COUNTS.put("runner-jay", 120);
  }

  private SocialGraph() {}

  public static List<String> authors() {
    return List.copyOf(FOLLOWER_COUNTS.keySet());
  }

  public static int followerCount(String authorId) {
    return FOLLOWER_COUNTS.getOrDefault(authorId, 0);
  }

  public static List<String> readers() {
    return List.of("reader-1", "reader-2");
  }

  public static List<String> followeesOf(String readerId) {
    return FOLLOWEES.getOrDefault(readerId, List.of());
  }

  public static void wireInto(FeedService service) {
    FOLLOWER_COUNTS.forEach(
        (author, total) ->
            followersFor(author, total).forEach(follower -> service.follow(follower, author)));
  }

  private static List<String> followersFor(String authorId, int total) {
    List<String> namedFollowers =
        readers().stream().filter(reader -> followeesOf(reader).contains(authorId)).toList();
    int synthetic = Math.max(0, total - namedFollowers.size());
    return Stream.concat(
            namedFollowers.stream(),
            IntStream.rangeClosed(1, synthetic).mapToObj(index -> authorId + "-fan-" + index))
        .toList();
  }
}
