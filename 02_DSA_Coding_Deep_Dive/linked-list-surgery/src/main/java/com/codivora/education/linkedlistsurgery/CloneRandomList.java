package com.codivora.education.linkedlistsurgery;

public final class CloneRandomList {

  private CloneRandomList() {}

  public static RandomNode copyRandomList(RandomNode head) {
    if (head == null) return null;
    for (RandomNode cur = head; cur != null; cur = cur.next.next) {
      RandomNode copy = new RandomNode(cur.val);
      copy.next = cur.next;
      cur.next = copy;
    }
    for (RandomNode cur = head; cur != null; cur = cur.next.next) {
      if (cur.random != null) cur.next.random = cur.random.next;
    }
    RandomNode dummy = new RandomNode(0), copyTail = dummy;
    for (RandomNode cur = head; cur != null; cur = cur.next) {
      copyTail.next = cur.next;
      copyTail = copyTail.next;
      cur.next = cur.next.next;
    }
    return dummy.next;
  }
}
