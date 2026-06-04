package com.example.deliveryorderservice.client;

import com.example.deliveryorderservice.dto.CourierResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;


@FeignClient(name = "courier-service", url = "http://localhost:8082")
public interface CourierClient {

    @GetMapping("/couriers/available")
    CourierResponse getAvailableCourier();
}
