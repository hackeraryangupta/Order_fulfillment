
package com.fulfillment.orderservice.dto;

import com.fulfillment.orderservice.enums.ReservationStatus;

public class ReservationResponse {

    private String orderId;
    private String sku;
    private Integer quantity;
    private ReservationStatus status;

    public ReservationResponse() {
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

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }
}
