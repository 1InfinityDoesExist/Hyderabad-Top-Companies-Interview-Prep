package com.codivora.education.outboxpattern.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record CreateOrderRequest(
    @NotBlank String customerId,
    @NotBlank String sku,
    @NotNull @Positive Integer quantity,
    @NotNull @Positive BigDecimal amount) {}
