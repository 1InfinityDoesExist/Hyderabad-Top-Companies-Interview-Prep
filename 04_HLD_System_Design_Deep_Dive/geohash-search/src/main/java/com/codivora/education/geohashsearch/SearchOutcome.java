package com.codivora.education.geohashsearch;

import java.util.List;

public record SearchOutcome(
    String strategy, List<String> cellsScanned, int candidatesExamined, List<NearbyMatch> matches) {

  public List<String> matchedNames() {
    return matches.stream().map(match -> match.point().name()).toList();
  }
}
