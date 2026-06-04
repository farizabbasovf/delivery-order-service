package com.example.deliveryorderservice.events;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderAssignedEvent {

    private String orderId;
    private String courierId;
    private String customerId;
}
