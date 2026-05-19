package com.ecommerce.order_service.service.Impl;

import com.ecommerce.order_service.dto.OrderRequest;
import com.ecommerce.order_service.dto.OrderResponse;
import com.ecommerce.order_service.exception.ResourceNotFoundException;
import com.ecommerce.order_service.mapper.OrderMapper;
import com.ecommerce.order_service.model.Order;
import com.ecommerce.order_service.model.OrderLineItems;
import com.ecommerce.order_service.repository.OrderRepository;
import com.ecommerce.order_service.service.OrderService;
import com.ecommerce.order_service.service.Client.InventoryClient;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import com.ecommerce.order_service.event.OrderPlacedEvent;

@Service
@RequiredArgsConstructor
@Slf4j
@RefreshScope
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    // private final InventoryClient inventoryClient;
    private final RabbitTemplate rabbitTemplate;

    @Value("${order.enabled:true}")
    private boolean ordersEnabled;

    public OrderResponse fallbackMethod(OrderRequest orderRequest, String userId,
            Throwable throwable) {
        log.error("Error al procesar la orden: {}", throwable.getMessage());
        throw new RuntimeException("El servicio de ordenes no esta disponible.");
    }

    @Override
    @Transactional
    // @CircuitBreaker(name = "inventory", fallbackMethod = "fallbackMethod")
    // @Retry(name = "inventory")
    public OrderResponse placeOrder(OrderRequest orderRequest, String userId) {
        log.info("Colocando nueva orden...");

        if (!ordersEnabled) {
            log.warn("ORDENES DESHABILITADAS: No se pueden crear nuevas ordenes.");
            throw new RuntimeException("El servicio de ordenes no esta habilitado.");
        }

        // Mapeo manual de items para asegurar la lista
        List<OrderLineItems> orderLineItems = orderRequest.getOrderLineItemsList()
                .stream()
                .map(orderMapper::toOrderLineItems)
                .toList();

        // for (OrderLineItems orderLineItem : orderLineItems) {
        // String sku = orderLineItem.getSku();
        // Integer quantity = orderLineItem.getQuantity();

        // try {
        // // webClientBuilder.build().put()
        // // .uri("http://localhost:8082/api/v1/inventory/reduce/" + sku,
        // // uriBuilder -> uriBuilder
        // // .queryParam("quantity", quantity)
        // // .build())
        // // .retrieve()
        // // .bodyToMono(String.class)
        // // .block();
        // // esto es antes de las http interfaces, ayuda a la limpieza del codigo

        // inventoryClient.reduceStock(sku, quantity);
        // } catch (Exception e) {
        // log.error("Error al procesar la orden: {}", e.getMessage());
        // throw new IllegalArgumentException(
        // "No se pudo procesar la orden: Stock insuficiente o producto no disponible");
        // }
        // }

        Order order = new Order();
        order.setUserId(userId);
        order.setOrderNumber(UUID.randomUUID().toString());
        order.setOrderLineItemsList(orderLineItems);

        // Guardamos y capturamos la entidad persistida
        Order savedOrder = orderRepository.save(order);
        log.info("Orden guardada con éxito. ID: {}", savedOrder.getId());

        List<OrderPlacedEvent.OrderItemEvent> orderItems = savedOrder.getOrderLineItemsList().stream()
                .map(item -> new OrderPlacedEvent.OrderItemEvent(
                        item.getSku(),
                        item.getQuantity(),
                        item.getPrice().toString()))
                .toList();

        OrderPlacedEvent event = new OrderPlacedEvent(savedOrder.getOrderNumber(), orderRequest.getEmail(), orderItems);

        rabbitTemplate.convertAndSend("order-events", "order.placed", event);
        log.info("Orden colocada a RabbitMQ con éxito. Número de orden: {}", savedOrder.getOrderNumber());

        return orderMapper.toOrderResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden", "id", id));
        return orderMapper.toOrderResponse(order);
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Orden", "id", id);
        }
        orderRepository.deleteById(id);
        log.info("Orden eliminada. ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrders(String userId, boolean isAdmin) {
        List<Order> orders;
        if (isAdmin) {
            orders = orderRepository.findAll();
        } else {
            orders = orderRepository.findByUserId(userId);
        }
        return orders.stream()
                .map(orderMapper::toOrderResponse)
                .toList();
    }
}
