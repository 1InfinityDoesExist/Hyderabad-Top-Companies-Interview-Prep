package com.codivora.education.inmemoryrdbms;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class Table {

  private final String name;
  private final List<Column> columns;
  private final List<Map<String, Object>> rows = new ArrayList<>();
  private final Map<String, Map<Object, Set<Integer>>> indexes = new HashMap<>();

  public Table(String name, List<Column> columns) {
    this.name = name;
    this.columns = columns;
    for (Column c : columns) {
      if (c.unique()) {
        indexes.put(c.name(), new HashMap<>());
      }
    }
  }

  public synchronized void insert(Map<String, Object> row) {
    for (Column c : columns) {
      if (c.unique()) {
        Object value = row.get(c.name());
        Map<Object, Set<Integer>> index = indexes.get(c.name());
        if (index.containsKey(value)) {
          throw new IllegalArgumentException("Unique constraint violated on " + c.name());
        }
      }
    }
    int rowIndex = rows.size();
    rows.add(row);
    for (Column c : columns) {
      if (c.unique()) {
        indexes
            .get(c.name())
            .computeIfAbsent(row.get(c.name()), k -> new HashSet<>())
            .add(rowIndex);
      }
    }
  }

  public List<Map<String, Object>> selectWhere(String column, Object value) {
    Map<Object, Set<Integer>> index = indexes.get(column);
    if (index != null) {
      return index.getOrDefault(value, Set.of()).stream().map(rows::get).toList();
    }
    return rows.stream().filter(r -> Objects.equals(r.get(column), value)).toList();
  }

  public boolean isIndexed(String column) {
    return indexes.containsKey(column);
  }

  public String name() {
    return name;
  }

  public List<Column> columns() {
    return columns;
  }

  public synchronized int rowCount() {
    return rows.size();
  }
}
