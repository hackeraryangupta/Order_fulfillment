package com.fulfillment.orderservice.dto;

import java.time.Instant;
import java.util.UUID;

import com.fulfillment.orderservice.enums.OrderStatus;


public class OrderResponse {

    private UUID id;
    private String sku;
    private Integer quantity;
    private OrderStatus status;
    private Instant createdAt;

    public OrderResponse(UUID id, String sku, Integer quantity,
                         OrderStatus status, Instant createdAt) {
        this.id = id;
        this.sku = sku;
        this.quantity = quantity;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}