package com.fulfillment.inventory_service.dto;

public class InventoryResponse {
    private String sku;
    private Integer quantity;
    public InventoryResponse(String sku,Integer quantity){
        this.sku=sku;
        this.quantity=quantity;
    }
    public String getSku(){
        return sku;
    }
    public Integer getQuantity(){
        return quantity;
    }
}
