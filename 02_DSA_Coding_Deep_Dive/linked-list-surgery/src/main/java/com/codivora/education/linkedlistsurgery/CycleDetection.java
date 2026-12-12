package com.codivora.education.linkedlistsurgery;

public final class CycleDetection {

  private CycleDetection() {}

  public static boolean hasCycle(ListNode head) {
    ListNode slow = head;
    ListNode fast = head;
    while (fast != null && fast.next != null) {
      slow = slow.next;
      fast = fast.next.next;
      if (slow == fast) return true;
    }
    return false;
  }

  public static ListNode detectCycleStart(ListNode head) {
    ListNode slow = head;
    ListNode fast = head;
    boolean cycleFound = false;
    while (fast != null && fast.next != null) {
      slow = slow.next;
      fast = fast.next.next;
      if (slow == fast) {
        cycleFound = true;
        break;
      }
    }
    if (!cycleFound) return null;
    slow = head;
    while (slow != fast) {
      slow = slow.next;
      fast = fast.next;
    }
    return slow;
  }

  public static void removeCycle(ListNode head) {
    ListNode cycleStart = detectCycleStart(head);
    if (cycleStart == null) return;
    ListNode node = cycleStart;
    while (node.next != cycleStart) {
      node = node.next;
    }
    node.next = null;
  }
}
