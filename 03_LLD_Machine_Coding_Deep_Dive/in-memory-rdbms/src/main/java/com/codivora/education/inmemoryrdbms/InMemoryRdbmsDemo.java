package com.codivora.education.inmemoryrdbms;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class InMemoryRdbmsDemo {

  private InMemoryRdbmsDemo() {}

  public static void main(String[] args) {
    Table employees =
        new Table(
            "employees",
            List.of(
                new Column("id", ColumnType.INT, true),
                new Column("email", ColumnType.STRING, true),
                new Column("department", ColumnType.STRING, false),
                new Column("salary", ColumnType.DECIMAL, false)));

    System.out.println("=== CREATE TABLE " + employees.name() + " ===");
    employees.columns().forEach(c -> System.out.println("  " + describe(c)));

    System.out.println();
    System.out.println("=== INSERT ===");
    insert(employees, 1, "asha@codivora.dev", "platform", "180000");
    insert(employees, 2, "bilal@codivora.dev", "platform", "165000");
    insert(employees, 3, "chitra@codivora.dev", "payments", "195000");
    insert(employees, 4, "dev@codivora.dev", "payments", "150000");
    insert(employees, 5, "esha@codivora.dev", "platform", "210000");
    System.out.println("rows = " + employees.rowCount());

    System.out.println();
    System.out.println("=== SELECT on an indexed column (hash lookup) ===");
    query(employees, "email", "chitra@codivora.dev");
    query(employees, "id", 4);

    System.out.println();
    System.out.println("=== SELECT on a non-indexed column (full scan) ===");
    query(employees, "department", "platform");
    query(employees, "department", "legal");

    System.out.println();
    System.out.println("=== Unique constraint ===");
    tryInsert(employees, 6, "asha@codivora.dev", "payments", "175000");
    tryInsert(employees, 1, "farhan@codivora.dev", "payments", "175000");
    System.out.println("rows after rejected inserts = " + employees.rowCount());
    tryInsert(employees, 6, "farhan@codivora.dev", "payments", "175000");
    System.out.println("rows after the valid insert = " + employees.rowCount());
  }

  private static String describe(Column column) {
    return column.name() + " " + column.type() + (column.unique() ? " UNIQUE (indexed)" : "");
  }

  private static void insert(Table table, int id, String email, String department, String salary) {
    Map<String, Object> row = new LinkedHashMap<>();
    row.put("id", id);
    row.put("email", email);
    row.put("department", department);
    row.put("salary", new BigDecimal(salary));
    table.insert(row);
    System.out.println("  inserted " + row);
  }

  private static void tryInsert(
      Table table, int id, String email, String department, String salary) {
    try {
      insert(table, id, email, department, salary);
    } catch (IllegalArgumentException e) {
      System.out.println("  rejected id=" + id + " email=" + email + " : " + e.getMessage());
    }
  }

  private static void query(Table table, String column, Object value) {
    List<Map<String, Object>> result = table.selectWhere(column, value);
    String plan = table.isIndexed(column) ? "INDEX SCAN" : "SEQ SCAN";
    System.out.println(
        "SELECT * FROM employees WHERE "
            + column
            + " = "
            + value
            + "   ["
            + plan
            + "] -> "
            + result.size()
            + " row(s)");
    result.forEach(row -> System.out.println("    " + row));
  }
}
