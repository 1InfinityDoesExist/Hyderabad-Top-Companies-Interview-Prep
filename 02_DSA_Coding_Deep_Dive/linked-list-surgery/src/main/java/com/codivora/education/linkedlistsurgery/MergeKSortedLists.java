package com.codivora.education.linkedlistsurgery;

import java.util.Comparator;
import java.util.PriorityQueue;

public final class MergeKSortedLists {

  private MergeKSortedLists() {}

  public static ListNode mergeKLists(ListNode[] lists) {
    PriorityQueue<ListNode> heap = new PriorityQueue<>(Comparator.comparingInt(node -> node.val));
    for (ListNode list : lists) {
      if (list != null) heap.add(list);
    }
    ListNode dummy = new ListNode(0);
    ListNode tail = dummy;
    while (!heap.isEmpty()) {
      ListNode smallest = heap.poll();
      tail.next = smallest;
      tail = tail.next;
      if (smallest.next != null) heap.add(smallest.next);
    }
    return dummy.next;
  }
}
