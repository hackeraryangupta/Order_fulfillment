
package com.fulfillment.orderservice.client;

import com.fulfillment.orderservice.dto.ReservationRequest;
import com.fulfillment.orderservice.dto.ReservationResponse;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "inventory-service")
public interface InventoryClient {

    @PutMapping("/internal/reservations/{orderId}")
    ReservationResponse reserve(
            @PathVariable("orderId") String orderId,
            @RequestBody ReservationRequest request
    );
}
