package com.fulfillment.orderservice.dto;

import java.util.List;

public class OrderPageResponse {

    private int page;
    private int size;
    private List<OrderResponse> items;

    public OrderPageResponse(int page, int size,
                             List<OrderResponse> items) {
        this.page = page;
        this.size = size;
        this.items = items;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public List<OrderResponse> getItems() {
        return items;
    }
}