package com.codivora.education.arraysmatrixgreedy;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class RankedChoiceVoting {

  private RankedChoiceVoting() {}

  public static List<String> rankCandidates(List<List<String>> ballots) {
    Map<String, Integer> firstChoiceCounts = new HashMap<>();
    for (List<String> ballot : ballots) {
      if (!ballot.isEmpty()) firstChoiceCounts.merge(ballot.get(0), 1, Integer::sum);
    }
    return firstChoiceCounts.entrySet().stream()
        .sorted(
            Comparator.<Map.Entry<String, Integer>>comparingInt(Map.Entry::getValue)
                .reversed()
                .thenComparing(Map.Entry::getKey))
        .map(Map.Entry::getKey)
        .toList();
  }
}
