package com.example.inventory.service;

import com.example.inventory.dto.OrderEvent;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InventoryServiceTest {

    @Test
    void shouldReserveStockWhenEnoughIsAvailable() {
        var service = new InventoryService();

        var result = service.process(new OrderEvent("order-1", "item-1", 4));

        assertThat(result.status()).isEqualTo(InventoryService.Status.ACCEPTED);
        assertThat(result.remainingStock()).isEqualTo(6);
    }

    @Test
    void shouldIgnoreDuplicateOrder() {
        var service = new InventoryService();
        var order = new OrderEvent("order-1", "item-1", 4);

        service.process(order);
        var duplicate = service.process(order);

        assertThat(duplicate.status()).isEqualTo(InventoryService.Status.DUPLICATE);
        assertThat(duplicate.remainingStock()).isEqualTo(6);
    }

    @Test
    void shouldRejectOrderWhenStockIsInsufficient() {
        var service = new InventoryService();

        var result = service.process(new OrderEvent("order-2", "item-2", 10));

        assertThat(result.status()).isEqualTo(InventoryService.Status.REJECTED);
        assertThat(result.remainingStock()).isEqualTo(5);
    }
}
