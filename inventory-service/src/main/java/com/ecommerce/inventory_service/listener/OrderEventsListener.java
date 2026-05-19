package com.ecommerce.inventory_service.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.ecommerce.inventory_service.event.OrderPlacedEvent;
import com.ecommerce.inventory_service.service.InventoryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventsListener {

    private final InventoryService inventoryService;

    @RabbitListener(queues = "inventory-queue")
    public void handleOrderPlacedEvent(OrderPlacedEvent event) {
        log.info("evento OrderPlacedEvent recibido {}", event);
        event.items().forEach(item -> {
            try {
                inventoryService.reduceStock(item.sku(), item.quantity());
                log.info("Stock reducido para el item {} -> Cantidad: {}", item.sku(), item.quantity());
            } catch (Exception e) {
                log.error("Error al reducir el stock para el item {} -> Cantidad: {}", item.sku(), item.quantity());
                throw e;
            }
        });
    }
}
