package com.example.orderservice.messaging;

import com.example.orderservice.config.RabbitMQConfig;
import com.example.orderservice.dto.OrderCreatedMessage;
import com.example.orderservice.dto.OrderResponse;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderEventProducer {

    private final RabbitTemplate rabbitTemplate;

    public OrderEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendOrderCreated(OrderResponse order) {
        OrderCreatedMessage message = new OrderCreatedMessage(
                order.id(),
                order.customerName(),
                order.items().stream()
                        .map(i -> new OrderCreatedMessage.Item(i.menuItemId(), i.quantity()))
                        .toList());
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.ORDER_EXCHANGE,
                    RabbitMQConfig.ORDER_ROUTING_KEY,
                    message);
            System.out.println("Producer - Đã gửi order.created: " + message);
        } catch (AmqpException ex) {
            System.err.println("Producer - Không gửi được order.created cho đơn "
                    + order.id() + ": " + ex.getMessage());
        }
    }
}