package com.example.deliveryorderservice.events;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderCreatedEvent {

    private String orderId;
    private String courierId;
    private String customerId;
    private String pickupAddress;
    private String deliveryAddress;
    private BigDecimal price;
    private LocalDateTime createdAt;

    public OrderCreatedEvent(String id, String customerId, String courierId, BigDecimal price) {
    }
}
