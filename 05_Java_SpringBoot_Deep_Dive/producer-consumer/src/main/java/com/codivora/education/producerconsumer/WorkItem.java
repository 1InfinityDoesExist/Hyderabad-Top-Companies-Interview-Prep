package com.codivora.education.producerconsumer;

public record WorkItem(int id, boolean poisonPill) {

  private static final WorkItem POISON = new WorkItem(-1, true);

  public static WorkItem of(int id) {
    return new WorkItem(id, false);
  }

  public static WorkItem poison() {
    return POISON;
  }
}
