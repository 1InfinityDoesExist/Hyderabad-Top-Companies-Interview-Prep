package com.codivora.education.trieunionfind;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

public final class AccountsMerge {

  private AccountsMerge() {}

  public static List<List<String>> accountsMerge(List<List<String>> accounts) {
    Map<String, Integer> emailToId = new HashMap<>();
    Map<String, String> emailToName = new HashMap<>();
    int id = 0;
    for (List<String> account : accounts) {
      String name = account.get(0);
      for (int i = 1; i < account.size(); i++) {
        String email = account.get(i);
        emailToId.putIfAbsent(email, id++);
        emailToName.put(email, name);
      }
    }

    UnionFind unionFind = new UnionFind(id);
    for (List<String> account : accounts) {
      int firstId = emailToId.get(account.get(1));
      for (int i = 2; i < account.size(); i++) {
        unionFind.union(firstId, emailToId.get(account.get(i)));
      }
    }

    Map<Integer, TreeSet<String>> rootToEmails = new HashMap<>();
    for (String email : emailToId.keySet()) {
      int root = unionFind.find(emailToId.get(email));
      rootToEmails.computeIfAbsent(root, key -> new TreeSet<>()).add(email);
    }

    List<List<String>> result = new ArrayList<>();
    for (TreeSet<String> emails : rootToEmails.values()) {
      String name = emailToName.get(emails.first());
      List<String> merged = new ArrayList<>();
      merged.add(name);
      merged.addAll(emails);
      result.add(merged);
    }
    return result;
  }
}
