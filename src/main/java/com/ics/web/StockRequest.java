package com.ics.web;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record StockRequest(
        @NotNull(message = "Select a product.") @Positive(message = "Select a product.") Integer productId,
        @NotNull(message = "Quantity is required.") @Positive(message = "Quantity must be greater than zero.") Integer quantity,
        LocalDateTime transactionDate,
        String notes) {
}
