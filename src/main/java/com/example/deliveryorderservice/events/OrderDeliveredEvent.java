package com.example.deliveryorderservice.events;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderDeliveredEvent {

    private String orderId;
    private String courierId;
    private String customerId;
    private BigDecimal orderPrice;
    private LocalDateTime deliveryAt;
}
