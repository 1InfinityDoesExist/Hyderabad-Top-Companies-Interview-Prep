package com.codivora.education.arraysmatrixgreedy;

import java.util.Arrays;

public final class MinimumPlatforms {

  private MinimumPlatforms() {}

  public static int findPlatforms(int[] arrivals, int[] departures) {
    int[] sortedArrivals = arrivals.clone();
    int[] sortedDepartures = departures.clone();
    Arrays.sort(sortedArrivals);
    Arrays.sort(sortedDepartures);
    int platformsNeeded = 0, maxPlatforms = 0, arrivalIndex = 0, departureIndex = 0;
    while (arrivalIndex < sortedArrivals.length && departureIndex < sortedDepartures.length) {
      if (sortedArrivals[arrivalIndex] <= sortedDepartures[departureIndex]) {
        platformsNeeded++;
        maxPlatforms = Math.max(maxPlatforms, platformsNeeded);
        arrivalIndex++;
      } else {
        platformsNeeded--;
        departureIndex++;
      }
    }
    return maxPlatforms;
  }
}
