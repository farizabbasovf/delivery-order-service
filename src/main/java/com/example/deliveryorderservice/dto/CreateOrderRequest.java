package com.example.deliveryorderservice.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateOrderRequest {

    private String pickupAddress;

    private String deliveryAddress;

    private String customerId;
}
