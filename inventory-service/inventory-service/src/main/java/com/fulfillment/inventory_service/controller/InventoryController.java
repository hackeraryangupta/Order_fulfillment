
package com.fulfillment.inventory_service.controller;

import com.fulfillment.inventory_service.dto.InventoryResponse;
import com.fulfillment.inventory_service.dto.ReplenishmentRequest;
import com.fulfillment.inventory_service.dto.ReservationRequest;
import com.fulfillment.inventory_service.dto.ReservationResponse;
import com.fulfillment.inventory_service.service.InventoryService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
public class InventoryController {

    private final InventoryService inventoryService;

    // Constructor injection
    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // 1. Get inventory details by SKU
    @GetMapping("/api/inventory/{sku}")
    public ResponseEntity<InventoryResponse> getInventory(
            @PathVariable("sku")
            @NotBlank(message = "SKU cannot be blank")
            @Pattern(
                    regexp = "^[A-Z0-9-]+$",
                    message = "SKU must contain uppercase letters, numbers or hyphens"
            )
            String sku) {

        InventoryResponse response =
                inventoryService.getInventory(sku);

        return ResponseEntity.ok(response);
    }

    // 2. Replenish inventory
    @PostMapping("/api/inventory/{sku}/replenishments")
    public ResponseEntity<InventoryResponse> replenish(
            @PathVariable("sku")
            @NotBlank(message = "SKU cannot be blank")
            @Pattern(
                    regexp = "^[A-Z0-9-]+$",
                    message = "Invalid SKU format"
            )
            String sku,

            @Valid @RequestBody ReplenishmentRequest request) {

        InventoryResponse response =
                inventoryService.replenish(sku, request);

        return ResponseEntity.ok(response);
    }

    // 3. Reserve inventory for an order
    @PutMapping("/internal/reservations/{orderId}")
    public ResponseEntity<ReservationResponse> reserve(
            @PathVariable("orderId")
            @NotBlank(message = "Order ID cannot be blank")
            String orderId,

            @Valid @RequestBody ReservationRequest request) {

        System.out.println(
                "Reservation API called. Order ID: " + orderId
        );

        ReservationResponse response =
                inventoryService.reserve(orderId, request);

        return ResponseEntity.ok(response);
    }

    // 4. Get reservation details by order ID
    @GetMapping("/internal/reservations/{orderId}")
    public ResponseEntity<ReservationResponse> getReservation(
            @PathVariable("orderId")
            @NotBlank(message = "Order ID cannot be blank")
            String orderId) {

        ReservationResponse response =
                inventoryService.getReservation(orderId);

        return ResponseEntity.ok(response);
    }
}
