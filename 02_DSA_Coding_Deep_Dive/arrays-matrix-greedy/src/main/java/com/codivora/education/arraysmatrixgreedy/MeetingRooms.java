package com.codivora.education.arraysmatrixgreedy;

import java.util.Arrays;
import java.util.PriorityQueue;

public final class MeetingRooms {

  private MeetingRooms() {}

  public static int minMeetingRooms(int[][] intervals) {
    Arrays.sort(intervals, (a, b) -> a[0] - b[0]);
    PriorityQueue<Integer> endTimes = new PriorityQueue<>();
    for (int[] interval : intervals) {
      if (!endTimes.isEmpty() && endTimes.peek() <= interval[0]) {
        endTimes.poll();
      }
      endTimes.add(interval[1]);
    }
    return endTimes.size();
  }
}
