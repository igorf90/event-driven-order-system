package com.example.inventory.messaging;

import com.example.inventory.config.RabbitConfig;
import com.example.inventory.dto.OrderEvent;
import com.example.inventory.service.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryConsumer {

    private static final Logger log = LoggerFactory.getLogger(InventoryConsumer.class);
    private final InventoryService inventoryService;

    public InventoryConsumer(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @RabbitListener(queues = RabbitConfig.ORDERS_QUEUE)
    public void consume(OrderEvent order) {
        var result = inventoryService.process(order);

        switch (result.status()) {
            case ACCEPTED -> log.info(
                    "ACCEPTED: Order {}. Reserved {} x {}. Remaining stock: {}",
                    order.orderId(), order.quantity(), order.itemId(), result.remainingStock()
            );
            case REJECTED -> log.info(
                    "REJECTED: Order {}. Not enough stock for {}. Requested: {}, available: {}",
                    order.orderId(), order.itemId(), order.quantity(), result.remainingStock()
            );
            case DUPLICATE -> log.info(
                    "DUPLICATE: Order {} was already processed. Ignoring.",
                    order.orderId()
            );
        }
    }
}
