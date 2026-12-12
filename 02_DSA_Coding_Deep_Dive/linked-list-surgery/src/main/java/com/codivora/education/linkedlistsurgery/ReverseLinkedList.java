package com.codivora.education.linkedlistsurgery;

public final class ReverseLinkedList {

  private ReverseLinkedList() {}

  public static ListNode reverse(ListNode head) {
    ListNode previous = null;
    ListNode current = head;
    while (current != null) {
      ListNode next = current.next;
      current.next = previous;
      previous = current;
      current = next;
    }
    return previous;
  }
}
