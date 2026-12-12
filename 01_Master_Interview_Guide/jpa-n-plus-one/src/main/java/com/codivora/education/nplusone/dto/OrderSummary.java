package com.codivora.education.nplusone.dto;

import java.util.List;

public record OrderSummary(Long orderId, String customerName, List<OrderItemSummary> items) {}
