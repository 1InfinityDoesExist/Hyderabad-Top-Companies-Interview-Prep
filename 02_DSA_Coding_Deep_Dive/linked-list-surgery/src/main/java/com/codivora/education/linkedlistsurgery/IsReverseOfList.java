package com.codivora.education.linkedlistsurgery;

import java.util.ArrayDeque;
import java.util.Deque;

public final class IsReverseOfList {

  private IsReverseOfList() {}

  public static boolean isReverse(ListNode a, ListNode b) {
    Deque<Integer> stack = new ArrayDeque<>();
    for (ListNode node = a; node != null; node = node.next) stack.push(node.val);
    for (ListNode node = b; node != null; node = node.next) {
      if (stack.isEmpty() || stack.pop() != node.val) return false;
    }
    return stack.isEmpty();
  }
}
