package com.example.inventory.dto;

public record OrderEvent(
        String orderId,
        String itemId,
        int quantity
) {
}
