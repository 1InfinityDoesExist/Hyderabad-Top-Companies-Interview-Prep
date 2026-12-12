package com.codivora.education.linkedlistsurgery;

public final class LinkedListSurgeryDemo {

  private LinkedListSurgeryDemo() {}

  public static void main(String[] args) {
    demoReverse();
    demoCycleDetection();
    demoMergeKSortedLists();
    demoCloneRandomList();
    demoIntersection();
    demoIsReverse();
  }

  private static void demoReverse() {
    ListNode head = buildList(1, 2, 3, 4, 5);
    System.out.println("ReverseLinkedList before: " + toDisplayString(head));
    ListNode reversed = ReverseLinkedList.reverse(head);
    System.out.println("ReverseLinkedList after:  " + toDisplayString(reversed));
    System.out.println();
  }

  private static void demoCycleDetection() {
    ListNode head = buildList(3, 2, 0, -4);
    ListNode cycleEntry = head.next;
    ListNode tail = head;
    while (tail.next != null) tail = tail.next;
    tail.next = cycleEntry;

    System.out.println("CycleDetection hasCycle before removal: " + CycleDetection.hasCycle(head));
    System.out.println(
        "CycleDetection start node value: " + CycleDetection.detectCycleStart(head).val);
    CycleDetection.removeCycle(head);
    System.out.println("CycleDetection hasCycle after removal:  " + CycleDetection.hasCycle(head));
    System.out.println("CycleDetection list after removal: " + toDisplayString(head));
    System.out.println();
  }

  private static void demoMergeKSortedLists() {
    ListNode[] lists = {buildList(1, 4, 5), buildList(1, 3, 4), buildList(2, 6)};
    System.out.println("MergeKSortedLists inputs:");
    for (ListNode list : lists) {
      System.out.println("  " + toDisplayString(list));
    }
    ListNode merged = MergeKSortedLists.mergeKLists(lists);
    System.out.println("MergeKSortedLists merged: " + toDisplayString(merged));
    System.out.println();
  }

  private static void demoCloneRandomList() {
    RandomNode seven = new RandomNode(7);
    RandomNode thirteen = new RandomNode(13);
    RandomNode eleven = new RandomNode(11);
    RandomNode ten = new RandomNode(10);
    RandomNode one = new RandomNode(1);
    seven.next = thirteen;
    thirteen.next = eleven;
    eleven.next = ten;
    ten.next = one;
    thirteen.random = seven;
    eleven.random = one;
    ten.random = eleven;
    one.random = seven;

    System.out.println("CloneRandomList original: " + toRandomDisplayString(seven));
    RandomNode clone = CloneRandomList.copyRandomList(seven);
    System.out.println("CloneRandomList clone:    " + toRandomDisplayString(clone));
    System.out.println("CloneRandomList original restored: " + toRandomDisplayString(seven));
    System.out.println("CloneRandomList shares no nodes: " + sharesNoNodes(seven, clone));
    System.out.println();
  }

  private static void demoIsReverse() {
    ListNode a = buildList(1, 2, 3, 4);
    ListNode exactReverse = buildList(4, 3, 2, 1);
    ListNode notReverse = buildList(4, 3, 1, 2);
    ListNode shorter = buildList(4, 3, 2);

    System.out.println();
    System.out.println("IsReverseOfList a: " + toDisplayString(a));
    System.out.println(
        "  vs "
            + toDisplayString(exactReverse)
            + " -> "
            + IsReverseOfList.isReverse(a, exactReverse));
    System.out.println(
        "  vs " + toDisplayString(notReverse) + " -> " + IsReverseOfList.isReverse(a, notReverse));
    System.out.println(
        "  vs " + toDisplayString(shorter) + " -> " + IsReverseOfList.isReverse(a, shorter));
  }

  private static void demoIntersection() {
    ListNode common = buildList(8, 4, 5);
    ListNode headA = buildList(4, 1);
    appendTail(headA, common);
    ListNode headB = buildList(5, 6, 1);
    appendTail(headB, common);

    System.out.println("IntersectionOfLinkedLists listA: " + toDisplayString(headA));
    System.out.println("IntersectionOfLinkedLists listB: " + toDisplayString(headB));
    ListNode intersection = IntersectionOfLinkedLists.getIntersectionNode(headA, headB);
    System.out.println(
        "IntersectionOfLinkedLists intersecting node value: "
            + (intersection == null ? "none" : intersection.val));
  }

  private static ListNode buildList(int... values) {
    ListNode dummy = new ListNode(0);
    ListNode tail = dummy;
    for (int value : values) {
      tail.next = new ListNode(value);
      tail = tail.next;
    }
    return dummy.next;
  }

  private static void appendTail(ListNode head, ListNode tailToAppend) {
    ListNode node = head;
    while (node.next != null) node = node.next;
    node.next = tailToAppend;
  }

  private static String toDisplayString(ListNode head) {
    StringBuilder builder = new StringBuilder();
    ListNode node = head;
    while (node != null) {
      builder.append(node.val);
      if (node.next != null) builder.append(" -> ");
      node = node.next;
    }
    return builder.toString();
  }

  private static String toRandomDisplayString(RandomNode head) {
    StringBuilder builder = new StringBuilder();
    RandomNode node = head;
    while (node != null) {
      builder.append("[").append(node.val).append(",");
      builder.append(node.random == null ? "null" : node.random.val).append("]");
      if (node.next != null) builder.append(" -> ");
      node = node.next;
    }
    return builder.toString();
  }

  private static boolean sharesNoNodes(RandomNode original, RandomNode clone) {
    RandomNode left = original;
    RandomNode right = clone;
    while (left != null && right != null) {
      if (left == right || (left.random != null && left.random == right.random)) return false;
      left = left.next;
      right = right.next;
    }
    return left == null && right == null;
  }
}
