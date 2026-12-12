package com.codivora.education.arraysmatrixgreedy;

import java.util.Arrays;
import java.util.List;

public final class ArraysMatrixGreedyDemo {

  private ArraysMatrixGreedyDemo() {}

  public static void main(String[] args) {
    int[][] spiralInput = {
      {1, 2, 3},
      {4, 5, 6},
      {7, 8, 9}
    };
    System.out.println("SpiralMatrix order: " + SpiralMatrix.spiralOrder(spiralInput));

    int[][] sortedMatrix = {
      {1, 4, 7, 11, 15},
      {2, 5, 8, 12, 19},
      {3, 6, 9, 16, 22},
      {10, 13, 14, 17, 24},
      {18, 21, 23, 26, 30}
    };
    System.out.println();
    System.out.println(
        "SearchSortedMatrix target=5 found: " + SearchSortedMatrix.searchMatrix(sortedMatrix, 5));
    System.out.println(
        "SearchSortedMatrix target=20 found: " + SearchSortedMatrix.searchMatrix(sortedMatrix, 20));

    int[] dupInput = {4, 3, 2, 7, 8, 2, 3, 1};
    System.out.println();
    System.out.println("FindDuplicates input: " + Arrays.toString(dupInput));
    System.out.println("Duplicates: " + FindDuplicates.findDuplicates(dupInput));

    int[] arrivals = {900, 940, 950, 1100, 1500, 1800};
    int[] departures = {910, 1200, 1120, 1130, 1900, 2000};
    System.out.println();
    System.out.println("MinimumPlatforms arrivals=" + Arrays.toString(arrivals));
    System.out.println("MinimumPlatforms departures=" + Arrays.toString(departures));
    System.out.println("Platforms needed: " + MinimumPlatforms.findPlatforms(arrivals, departures));

    int[] largestInput = {3, 30, 34, 5, 9};
    System.out.println();
    System.out.println("LargestNumber input: " + Arrays.toString(largestInput));
    System.out.println("Largest number: " + LargestNumber.largestNumber(largestInput));

    int[][] meetings = {{0, 30}, {5, 10}, {15, 20}};
    System.out.println();
    System.out.println("MeetingRooms intervals: " + Arrays.deepToString(meetings));
    System.out.println("Minimum rooms needed: " + MeetingRooms.minMeetingRooms(meetings));

    int[][] pairs = {{1, 2}, {7, 8}, {2, 3}, {3, 4}};
    System.out.println();
    System.out.println("MaxLengthPairChain pairs: " + Arrays.deepToString(pairs));
    System.out.println("Longest chain length: " + MaxLengthPairChain.findLongestChain(pairs));

    List<List<String>> ballots =
        List.of(
            List.of("alice", "bob", "carol"),
            List.of("bob", "alice"),
            List.of("alice", "carol"),
            List.of("carol", "bob"),
            List.of("bob", "carol"),
            List.of());
    System.out.println();
    System.out.println("RankedChoiceVoting ballots:");
    ballots.forEach(ballot -> System.out.println("  " + ballot));
    System.out.println("Ranking: " + RankedChoiceVoting.rankCandidates(ballots));

    List<List<Integer>> chunks =
        List.of(List.of(1, 5, 9), List.of(2, 3, 10), List.of(), List.of(4, 6, 7, 8));
    System.out.println();
    System.out.println("ExternalSorting sorted chunks: " + chunks);
    System.out.println("K-way merged: " + ExternalSorting.kWayMerge(chunks));
  }
}
