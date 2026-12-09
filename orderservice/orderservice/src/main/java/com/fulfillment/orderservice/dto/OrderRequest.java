package com.fulfillment.orderservice.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public class OrderRequest {

    @NotBlank(message = "SKU is required")
    @Pattern(
            regexp = "^[A-Z0-9-]+$",
            message = "SKU must contain uppercase letters, numbers or hyphens"
    )
    private String sku;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    @Max(value = 20, message = "Maximum order quantity is 20")
    private Integer quantity;

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}