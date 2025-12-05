package com.example.sales.infrastructure.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 建立訂單請求 DTO.
 */
public record CreateOrderRequest(
    @NotBlank(message = "customerId 不可為空")
    String customerId,

    @NotBlank(message = "productId 不可為空")
    String productId,

    @NotNull(message = "quantity 不可為空")
    @Min(value = 1, message = "quantity 必須大於 0")
    Integer quantity
) {
}
