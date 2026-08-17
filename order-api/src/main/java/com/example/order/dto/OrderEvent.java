package com.example.order.dto;

public record OrderEvent(
        String orderId,
        String itemId,
        int quantity
) {
}
