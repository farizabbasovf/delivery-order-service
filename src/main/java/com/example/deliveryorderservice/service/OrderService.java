package com.example.deliveryorderservice.service;

import com.example.deliveryorderservice.client.CourierClient;
import com.example.deliveryorderservice.dto.CourierResponse;
import com.example.deliveryorderservice.dto.CreateOrderRequest;
import com.example.deliveryorderservice.dto.OrderResponse;
import com.example.deliveryorderservice.entity.OrderEntity;
import com.example.deliveryorderservice.enums.OrderStatus;
import com.example.deliveryorderservice.events.OrderAssignedEvent;
import com.example.deliveryorderservice.events.OrderCreatedEvent;
import com.example.deliveryorderservice.events.OrderDeliveredEvent;
import com.example.deliveryorderservice.exception.NoCourierAvailableException;
import com.example.deliveryorderservice.repository.OrderRepository;
import feign.FeignException;
import jakarta.persistence.criteria.Order;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static com.example.deliveryorderservice.config.RabbitMQConfig.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final RabbitTemplate rabbitTemplate;
    private final CourierClient courierClient;


    public OrderResponse createOrder(CreateOrderRequest request) {
        CourierResponse courier = courierClient.getAvailableCourier();

        OrderEntity order = new OrderEntity();
        order.setPickupAddress(request.getPickupAddress());
        order.setDeliveryAddress(request.getDeliveryAddress());
        order.setCustomerId(request.getCustomerId());
        order.setCourierId(courier.getId());
        order.setPrice(new BigDecimal("5.00"));
        order.setStatus(OrderStatus.ASSIGNED);

        orderRepository.save(order);

        rabbitTemplate.convertAndSend(EXCHANGE, ORDER_CREATED_ROUTING_KEY,
                new OrderCreatedEvent(order.getId(), order.getCustomerId(), order.getCourierId(), order.getPrice()));

        rabbitTemplate.convertAndSend(EXCHANGE, ORDER_ASSIGNED_ROUTING_KEY,
                new OrderAssignedEvent(order.getId(), order.getCourierId(), order.getCustomerId()));

        return mapToResponse(order);
    }

    public OrderResponse markAsPickedUp(String orderId) {
        OrderEntity order = orderRepository.findById(orderId).orElseThrow();

        if (order.getStatus() != OrderStatus.ASSIGNED)
            throw new RuntimeException("Order must be ASSIGNED first");
        order.setStatus(OrderStatus.PICKED_UP);
        orderRepository.save(order);

        return mapToResponse(order);
    }

    public OrderResponse markAsDelivered(String orderId) {
        OrderEntity order = orderRepository.findById(orderId).orElseThrow();

        if (order.getStatus() != OrderStatus.PICKED_UP)
            throw new RuntimeException("Cannot deliver before PICKED_UP");
        order.setStatus(OrderStatus.DELIVERED);
        orderRepository.save(order);

        rabbitTemplate.convertAndSend(EXCHANGE, ORDER_DELIVERED_ROUTING_KEY,
                new OrderDeliveredEvent(order.getId(), order.getCourierId(), order.getCustomerId(), order.getPrice(), LocalDateTime.now()));

        return mapToResponse(order);
    }

    public OrderResponse getOrder(String orderId) {
        return mapToResponse(orderRepository.findById(orderId).orElseThrow());
    }

    public List<OrderResponse> getOrdersByCustomer(String customerId) {
        return orderRepository.findByCustomerId(customerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<OrderResponse> getOrdersByCourier(String courierId) {
        return orderRepository.findByCourierId(courierId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private OrderResponse mapToResponse(OrderEntity order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setPickupAddress(order.getPickupAddress());
        response.setDeliveryAddress(order.getDeliveryAddress());
        response.setCustomerId(order.getCustomerId());
        response.setCourierId(order.getCourierId());
        response.setPrice(order.getPrice());
        response.setStatus(order.getStatus());
        return response;
    }
}