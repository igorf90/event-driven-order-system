package com.example.order.messaging;

import com.example.order.config.RabbitConfig;
import com.example.order.dto.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class OrderPublisher {

    private static final Logger log = LoggerFactory.getLogger(OrderPublisher.class);
    private final RabbitTemplate rabbitTemplate;

    public OrderPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
        this.rabbitTemplate.setMandatory(true);
    }

    public void publish(OrderEvent event) {
        var correlationData = new CorrelationData(event.orderId());

        rabbitTemplate.convertAndSend(
                RabbitConfig.ORDERS_EXCHANGE,
                RabbitConfig.ORDERS_ROUTING_KEY,
                event,
                message -> {
                    message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                    return message;
                },
                correlationData
        );

        try {
            var confirm = correlationData.getFuture().get(3, TimeUnit.SECONDS);

            if (!confirm.isAck()) {
                throw new IllegalStateException("Broker rejected order event: " + confirm.getReason());
            }

            if (correlationData.getReturned() != null) {
                throw new IllegalStateException("Order event was returned as unroutable");
            }

            log.info("Published order event orderId={}", event.orderId());
        } catch (Exception e) {
            throw new IllegalStateException("Failed to publish order " + event.orderId(), e);
        }
    }
}
