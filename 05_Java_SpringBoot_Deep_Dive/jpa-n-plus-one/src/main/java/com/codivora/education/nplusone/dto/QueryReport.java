package com.codivora.education.nplusone.dto;

import java.util.List;

public record QueryReport(
    String strategy,
    int selectsExecuted,
    String expected,
    long elapsedMillis,
    int ordersReturned,
    Integer totalOrders,
    List<OrderSummary> orders) {}
