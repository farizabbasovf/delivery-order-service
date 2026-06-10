package com.example.deliveryorderservice.mapper;

import com.example.deliveryorderservice.dto.CreateOrderRequest;
import com.example.deliveryorderservice.dto.OrderResponse;
import com.example.deliveryorderservice.entity.OrderEntity;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {
    public OrderEntity toEntity(CreateOrderRequest request) {
     OrderEntity order = new OrderEntity();
     order.setPickupAddress(request.getPickupAddress());
     order.setDeliveryAddress(request.getDeliveryAddress());
     order.setCustomerId(request.getCustomerId());
     return order;
}

    public OrderResponse toResponse(OrderEntity order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setPickupAddress(order.getPickupAddress());
        response.setDeliveryAddress(order.getDeliveryAddress());
        response.setCustomerId(order.getCustomerId());
        response.setCourierId(order.getCourierId());
        response.setPrice(order.getPrice());
        response.setStatus(order.getStatus());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        return response;
    }
}
