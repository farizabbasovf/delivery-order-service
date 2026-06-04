package com.example.deliveryorderservice.repository;

import com.example.deliveryorderservice.entity.OrderEntity;
import com.example.deliveryorderservice.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity,String> {
    List<OrderEntity> findByCustomerId (String customerId);
    List<OrderEntity> findByCourierId (String courierId);
    List<OrderEntity> findByStatus(OrderStatus status);
}
