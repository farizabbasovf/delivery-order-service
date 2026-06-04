package com.example.deliveryorderservice.controller;

import com.example.deliveryorderservice.dto.OrderResponse;
import com.example.deliveryorderservice.repository.OrderRepository;
import com.example.deliveryorderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.hibernate.query.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;

    @GetMapping("/{id}")
    public OrderResponse getOrder(@PathVariable String id) {
        return orderService.getOrder(id);
    }

    @GetMapping("/customer/{customerId}")
    public List<OrderResponse> getByCustomer(@PathVariable String customerId) {
        return orderService.getOrdersByCustomer(customerId);
    }

    @GetMapping("/courier/{courirerId}")
    public List<OrderResponse> getByCourier(@PathVariable String courierId) {
        return orderService.getOrdersByCourier(courierId);
    }

    @PatchMapping("/{id}/pickup")
    public OrderResponse markAsPickedUp(@PathVariable String id) {

        return orderService.markAsPickedUp(id);
    }

    @PatchMapping("/{id}/deliver")
    public OrderResponse markAsDelivered(@PathVariable String id) {

        return orderService.markAsDelivered(id);
    }

}
