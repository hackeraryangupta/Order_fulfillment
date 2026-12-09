
package com.fulfillment.inventory_service.dto;

import com.fulfillment.inventory_service.entity.ReservationStatus;

public class ReservationResponse {

    private String orderId;
    private String sku;
    private Integer quantity;
    private ReservationStatus status;

    public ReservationResponse(
            String orderId,
            String sku,
            Integer quantity,
            ReservationStatus status
    ) {
        this.orderId = orderId;
        this.sku = sku;
        this.quantity = quantity;
        this.status = status;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getSku() {
        return sku;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public ReservationStatus getStatus() {
        return status;
    }
}
