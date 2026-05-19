package com.ecommerce.notification_service.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.ecommerce.notification_service.event.OrderPlacedEvent;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class OrderEventsListener {

    @RabbitListener(queues = "notification-queue")
    public void handleOrderPlacedEvent(OrderPlacedEvent event) {
        log.info("evento OrderPlacedEvent recibido {}", event);
        event.items().forEach(item -> {
            try {
                log.info("procesando item {}", item);
            } catch (Exception e) {
                log.error("error al procesar item {}", item, e);
            }
        });
    }

}
