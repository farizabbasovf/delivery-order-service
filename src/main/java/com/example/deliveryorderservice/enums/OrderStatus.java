package com.example.deliveryorderservice.enums;

import org.hibernate.generator.Assigned;

public enum OrderStatus {
    CREATED,
    ASSIGNED,
    PICKED_UP,
    DELIVERED,
    REJECTED
}
