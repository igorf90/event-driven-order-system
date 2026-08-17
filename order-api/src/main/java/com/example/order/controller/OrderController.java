package com.example.order.controller;

import com.example.order.dto.OrderEvent;
import com.example.order.dto.OrderRequest;
import com.example.order.messaging.OrderPublisher;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderPublisher orderPublisher;

    public OrderController(OrderPublisher orderPublisher) {
        this.orderPublisher = orderPublisher;
    }

    @PostMapping
    public ResponseEntity<String> createOrder(@Valid @RequestBody OrderRequest request) {
        var event = new OrderEvent(request.orderId(), request.itemId(), request.quantity());
        orderPublisher.publish(event);

        return ResponseEntity.accepted()
                .body("Order accepted for processing: " + request.orderId());
    }
}
