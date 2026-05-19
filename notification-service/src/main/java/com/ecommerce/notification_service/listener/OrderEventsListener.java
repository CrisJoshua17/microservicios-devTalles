package com.ecommerce.notification_service.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import com.ecommerce.notification_service.event.OrderPlacedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class OrderEventsListener {


    private final JavaMailSender mailSender;

    @RabbitListener(queues = "notification-queue")
    public void handleOrderPlacedEvent(OrderPlacedEvent event) {
        log.info("evento OrderPlacedEvent recibido {}", event);
        event.items().forEach(item -> {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom("pedidos@ecommerce.com");
                message.setTo(event.email());
                message.setSubject("Nuevo pedido Orden confirmada " + event.orderNumber());
                message.setText("Has realizado un nuevo pedido con el siguiente contenido: " + item);
                mailSender.send(message);
                log.info("procesando item {}", item);
            } catch (Exception e) {
                log.error("error al procesar item {}", item, e);
            }
        });
    }

}
