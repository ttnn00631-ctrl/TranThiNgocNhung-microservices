package com.example.menuservice.messaging;

import com.example.menuservice.config.RabbitMQConfig;
import com.example.menuservice.dto.OrderCreatedMessage;
import com.example.menuservice.exception.ResourceNotFoundException;
import com.example.menuservice.service.MenuItemService;
import com.example.menuservice.entity.ProcessedOrderEvent;
import com.example.menuservice.repository.ProcessedOrderEventRepository;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderCreatedConsumer {

    private final MenuItemService menuItemService;
    private final ProcessedOrderEventRepository processedOrderEventRepository;

    public OrderCreatedConsumer(MenuItemService menuItemService,
                                ProcessedOrderEventRepository processedOrderEventRepository) {
        this.menuItemService = menuItemService;
        this.processedOrderEventRepository = processedOrderEventRepository;
    }

    @Transactional
    @RabbitListener(queues = RabbitMQConfig.ORDER_QUEUE)
    public void handleOrderCreated(OrderCreatedMessage message) {
        System.out.println("Consumer - Nhận order.created: " + message);
        System.out.println("Consumer Thread: " + Thread.currentThread().getName());

        validate(message);
        if (processedOrderEventRepository.existsByOrderId(message.orderId())) {
            System.out.println("Consumer - Bỏ qua message trùng lặp của đơn " + message.orderId());
            return;
        }

        try {
            for (OrderCreatedMessage.Item item : message.items()) {
                menuItemService.increaseSoldCount(item.menuItemId(), item.quantity());
                System.out.println("Consumer - Đồ uống " + item.menuItemId()
                        + " +" + item.quantity() + " ly");
            }
            processedOrderEventRepository.save(new ProcessedOrderEvent(message.orderId()));
        } catch (ResourceNotFoundException ex) {
            throw new AmqpRejectAndDontRequeueException(ex.getMessage(), ex);
        }
    }

    private void validate(OrderCreatedMessage message) {
        String error = null;
        if (message == null || message.orderId() == null) {
            error = "Thiếu mã đơn hàng";
        } else if (message.items() == null || message.items().isEmpty()) {
            error = "Đơn " + message.orderId() + " không có đồ uống";
        } else {
            for (OrderCreatedMessage.Item item : message.items()) {
                if (item == null || item.menuItemId() == null || item.menuItemId() <= 0
                        || item.quantity() == null || item.quantity() <= 0) {
                    error = "Đơn " + message.orderId() + " có dòng đồ uống không hợp lệ: " + item;
                    break;
                }
            }
        }
        if (error != null) {
            System.err.println("Consumer - Message không hợp lệ, chuyển sang DLQ: " + error);
            throw new AmqpRejectAndDontRequeueException(error);
        }
    }
}