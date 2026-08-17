package com.example.inventory.service;

import com.example.inventory.dto.OrderEvent;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Service
public class InventoryService {

    private final Map<String, Integer> stock = new HashMap<>();
    private final Set<String> processedOrders = new HashSet<>();

    public InventoryService() {
        stock.put("item-1", 10);
        stock.put("item-2", 5);
        stock.put("item-3", 0);
    }

    public synchronized ProcessingResult process(OrderEvent order) {
        if (processedOrders.contains(order.orderId())) {
            return new ProcessingResult(Status.DUPLICATE, stock.getOrDefault(order.itemId(), 0));
        }

        int available = stock.getOrDefault(order.itemId(), 0);

        if (available >= order.quantity()) {
            int remaining = available - order.quantity();
            stock.put(order.itemId(), remaining);
            processedOrders.add(order.orderId());
            return new ProcessingResult(Status.ACCEPTED, remaining);
        }

        processedOrders.add(order.orderId());
        return new ProcessingResult(Status.REJECTED, available);
    }

    public enum Status {
        ACCEPTED,
        REJECTED,
        DUPLICATE
    }

    public record ProcessingResult(Status status, int remainingStock) {
    }
}
